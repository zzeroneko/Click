package com.example.final_project.service;

import com.example.final_project.DTO.OrderApiDTO;
import com.example.final_project.domain.Category;
import com.example.final_project.domain.Gender;
import com.example.final_project.entity.Color;
import com.example.final_project.entity.Item;
import com.example.final_project.entity.Member;
import com.example.final_project.entity.Order;
import com.example.final_project.entity.ProductOption;
import com.example.final_project.entity.Size;
import com.example.final_project.exception.CommerceException;
import com.example.final_project.repository.MemberRepository;
import com.example.final_project.repository.OrderRepository;
import com.example.final_project.repository.ProductOptionRepository;
import com.example.final_project.repository.SaleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerOrderServiceTest {
  @Mock
  private OrderRepository orderRepository;
  @Mock
  private MemberRepository memberRepository;
  @Mock
  private ProductOptionRepository productOptionRepository;
  @Mock
  private SaleRepository saleRepository;
  @InjectMocks
  private CustomerOrderService customerOrderService;

  private Member member;
  private ProductOption option;

  @BeforeEach
  void setUp() {
    member = Member.builder()
        .id(1L)
        .username("member")
        .name("Member")
        .age(25)
        .role(com.example.final_project.domain.Role.ROLE_USER)
        .build();
    Item item = Item.builder()
        .id(10L)
        .name("Server priced item")
        .price(20_000)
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
  void ignoresClientAmountsAndSnapshotsServerData() {
    when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
    when(productOptionRepository.findById(option.getId())).thenReturn(Optional.of(option));
    when(saleRepository.findByItemIdAndActiveTrue(10L)).thenReturn(Optional.empty());
    when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

    OrderApiDTO.CreateRequest request = new OrderApiDTO.CreateRequest(
        "Buyer",
        "12345",
        "Seoul server snapshot",
        "010-1234-5678",
        "buyer@example.test",
        "Door",
        List.of(new OrderApiDTO.LineRequest(10L, 20L, 30L, 2, "Fake name", 1))
    );

    OrderApiDTO.Response response = customerOrderService.create(1L, request);

    ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
    org.mockito.Mockito.verify(orderRepository).save(captor.capture());
    Order saved = captor.getValue();
    assertThat(saved.getAmount()).isEqualTo(40_000);
    assertThat(saved.getOrderItems()).singleElement().satisfies(line -> {
      assertThat(line.getPrice()).isEqualTo(20_000);
      assertThat(line.getItemName()).isEqualTo("Server priced item");
    });
    assertThat(response.amount()).isEqualTo(40_000);
    assertThat(response.shipping().address()).isEqualTo("Seoul server snapshot");
  }

  @Test
  void detailDoesNotExposeAnotherMembersOrder() {
    when(orderRepository.findByPaymentIdAndMemberId("another-order", 1L))
        .thenReturn(Optional.empty());

    assertThatThrownBy(() -> customerOrderService.detail(1L, "another-order"))
        .isInstanceOf(CommerceException.class)
        .extracting(exception -> ((CommerceException) exception).getCode())
        .isEqualTo("NOT_FOUND");
  }
}
