package com.example.final_project.service;

import com.example.final_project.domain.Category;
import com.example.final_project.domain.Gender;
import com.example.final_project.domain.OrderStatus;
import com.example.final_project.domain.Role;
import com.example.final_project.entity.Color;
import com.example.final_project.entity.Item;
import com.example.final_project.entity.Member;
import com.example.final_project.entity.Order;
import com.example.final_project.entity.OrderItem;
import com.example.final_project.entity.ProductOption;
import com.example.final_project.entity.Size;
import com.example.final_project.exception.CommerceException;
import com.example.final_project.payment.PortOnePaymentClient;
import com.example.final_project.repository.OrderRepository;
import com.example.final_project.repository.ProductOptionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentConfirmationServiceTest {
  @Mock
  private OrderRepository orderRepository;
  @Mock
  private ProductOptionRepository productOptionRepository;
  @Spy
  private OrderStatusTransitions orderStatusTransitions = new OrderStatusTransitions();
  @InjectMocks
  private PaymentConfirmationService paymentConfirmationService;

  private ProductOption option;
  private Member member;

  @BeforeEach
  void setUp() {
    member = Member.builder()
        .id(1L)
        .username("member")
        .name("Member")
        .age(25)
        .role(Role.ROLE_USER)
        .build();
    Item item = Item.builder()
        .id(10L)
        .name("Item")
        .price(10_000)
        .category(Category.TOPS)
        .gender(Gender.FEMALE)
        .view(0)
        .build();
    Color color = new Color();
    color.setId(20L);
    color.setName("Black");
    Size size = new Size("M");
    ReflectionTestUtils.setField(size, "id", 30L);
    option = new ProductOption(item, color, size, 5);
  }

  @Test
  void confirmsOnceAndDecrementsLockedInventory() {
    Order order = order(OrderStatus.PENDING, 20_000, 2);
    when(orderRepository.findByPaymentIdForUpdate("order-1")).thenReturn(Optional.of(order));
    when(productOptionRepository.findByIdForUpdate(option.getId())).thenReturn(Optional.of(option));

    var response = paymentConfirmationService.confirm(verified(20_000), 1L);

    assertThat(response.status()).isEqualTo(OrderStatus.PAID);
    assertThat(response.alreadyConfirmed()).isFalse();
    assertThat(option.getStock()).isEqualTo(3);
  }

  @Test
  void repeatedConfirmationIsIdempotent() {
    Order order = order(OrderStatus.PAID, 20_000, 2);
    when(orderRepository.findByPaymentIdForUpdate("order-1")).thenReturn(Optional.of(order));

    var response = paymentConfirmationService.confirm(verified(20_000), 1L);

    assertThat(response.alreadyConfirmed()).isTrue();
    assertThat(option.getStock()).isEqualTo(5);
    verify(productOptionRepository, never()).findByIdForUpdate(option.getId());
  }

  @Test
  void rejectsAmountMismatchWithoutTouchingInventory() {
    Order order = order(OrderStatus.PENDING, 20_000, 2);
    when(orderRepository.findByPaymentIdForUpdate("order-1")).thenReturn(Optional.of(order));

    assertThatThrownBy(() -> paymentConfirmationService.confirm(verified(1), 1L))
        .isInstanceOf(CommerceException.class)
        .extracting(exception -> ((CommerceException) exception).getCode())
        .isEqualTo("PAYMENT_AMOUNT_MISMATCH");
    assertThat(option.getStock()).isEqualTo(5);
    verify(productOptionRepository, never()).findByIdForUpdate(option.getId());
  }

  @Test
  void insufficientInventoryCannotBecomeNegative() {
    Order order = order(OrderStatus.PENDING, 60_000, 6);
    when(orderRepository.findByPaymentIdForUpdate("order-1")).thenReturn(Optional.of(order));
    when(productOptionRepository.findByIdForUpdate(option.getId())).thenReturn(Optional.of(option));

    assertThatThrownBy(() -> paymentConfirmationService.confirm(verified(60_000), 1L))
        .isInstanceOf(CommerceException.class)
        .extracting(exception -> ((CommerceException) exception).getCode())
        .isEqualTo("INSUFFICIENT_STOCK");
    assertThat(option.getStock()).isEqualTo(5);
    assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING);
  }

  private Order order(OrderStatus status, int amount, int quantity) {
    Order order = Order.builder()
        .paymentId("order-1")
        .amount(amount)
        .customer("Buyer")
        .shippingAddress("Seoul")
        .shippingPhone("01012345678")
        .status(status)
        .member(member)
        .build();
    order.addOrderItem(OrderItem.builder()
        .quantity(quantity)
        .price(10_000)
        .itemName("Item")
        .colorName("Black")
        .sizeName("M")
        .member(member)
        .order(order)
        .productOption(option)
        .build());
    return order;
  }

  private PortOnePaymentClient.VerifiedPayment verified(long amount) {
    return new PortOnePaymentClient.VerifiedPayment("order-1", "PAID", amount, "KRW");
  }
}
