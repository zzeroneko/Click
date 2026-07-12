package com.example.final_project.service;

import com.example.final_project.DTO.OrderApiDTO;
import com.example.final_project.domain.OrderStatus;
import com.example.final_project.domain.ProductOptionId;
import com.example.final_project.entity.Member;
import com.example.final_project.entity.Order;
import com.example.final_project.entity.OrderItem;
import com.example.final_project.entity.ProductOption;
import com.example.final_project.entity.Sale;
import com.example.final_project.exception.CommerceException;
import com.example.final_project.repository.MemberRepository;
import com.example.final_project.repository.OrderRepository;
import com.example.final_project.repository.ProductOptionRepository;
import com.example.final_project.repository.SaleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CustomerOrderService {
  private final OrderRepository orderRepository;
  private final MemberRepository memberRepository;
  private final ProductOptionRepository productOptionRepository;
  private final SaleRepository saleRepository;

  @Transactional
  public OrderApiDTO.Response create(Long memberId, OrderApiDTO.CreateRequest request) {
    Member member = memberRepository.findById(memberId)
        .orElseThrow(() -> notFound("회원을 찾을 수 없습니다."));
    String paymentId = "payment-" + UUID.randomUUID();

    Map<ProductOptionId, Integer> quantities = mergeQuantities(request.items());
    Map<ProductOptionId, ProductOption> options = new LinkedHashMap<>();
    Map<Long, Integer> prices = new LinkedHashMap<>();
    LocalDateTime now = LocalDateTime.now();
    int totalAmount = 0;

    for (Map.Entry<ProductOptionId, Integer> line : quantities.entrySet()) {
      ProductOption option = productOptionRepository.findById(line.getKey())
          .orElseThrow(() -> notFound("선택한 상품 옵션을 찾을 수 없습니다."));
      int quantity = line.getValue();
      if (option.getStock() < quantity) {
        throw new CommerceException(
            HttpStatus.CONFLICT, "INSUFFICIENT_STOCK", "선택한 상품 옵션의 재고가 부족합니다.");
      }

      int unitPrice = effectivePrice(option, now);
      try {
        totalAmount = Math.addExact(totalAmount, Math.multiplyExact(unitPrice, quantity));
      } catch (ArithmeticException exception) {
        throw new CommerceException(
            HttpStatus.BAD_REQUEST, "ORDER_AMOUNT_OVERFLOW", "주문 금액이 허용 범위를 초과합니다.");
      }
      options.put(line.getKey(), option);
      prices.put(option.getItem().getId(), unitPrice);
    }

    Order order = Order.builder()
        .paymentId(paymentId)
        .amount(totalAmount)
        .customer(request.customer().trim())
        .postcode(trimToNull(request.postcode()))
        .shippingAddress(request.address().trim())
        .shippingPhone(request.phone().replaceAll("[^0-9+]", ""))
        .shippingEmail(trimToNull(request.email()))
        .deliveryRequest(trimToNull(request.deliveryRequest()))
        .received(false)
        .status(OrderStatus.PENDING)
        .member(member)
        .build();

    for (Map.Entry<ProductOptionId, Integer> line : quantities.entrySet()) {
      ProductOption option = options.get(line.getKey());
      order.addOrderItem(OrderItem.builder()
          .quantity(line.getValue())
          .price(prices.get(option.getItem().getId()))
          .itemName(option.getItem().getName())
          .colorName(option.getColor().getName())
          .sizeName(option.getSize().getName())
          .member(member)
          .order(order)
          .productOption(option)
          .build());
    }

    try {
      return OrderApiDTO.Response.from(orderRepository.save(order));
    } catch (DataIntegrityViolationException exception) {
      throw new CommerceException(
          HttpStatus.CONFLICT,
          "DUPLICATE_PAYMENT_ID",
          "이미 사용된 paymentId입니다.",
          exception
      );
    }
  }

  @Transactional(readOnly = true)
  public List<OrderApiDTO.Response> list(Long memberId) {
    return orderRepository.findAllByMemberIdOrderByCreatedDesc(memberId).stream()
        .map(OrderApiDTO.Response::from)
        .toList();
  }

  @Transactional(readOnly = true)
  public OrderApiDTO.Response detail(Long memberId, String identifier) {
    Order order = orderRepository.findByPaymentIdAndMemberId(identifier, memberId)
        .orElseGet(() -> parseId(identifier)
            .flatMap(id -> orderRepository.findByIdAndMemberId(id, memberId))
            .orElseThrow(() -> notFound("주문을 찾을 수 없습니다.")));
    return OrderApiDTO.Response.from(order);
  }

  private Map<ProductOptionId, Integer> mergeQuantities(List<OrderApiDTO.LineRequest> lines) {
    Map<ProductOptionId, Integer> quantities = new LinkedHashMap<>();
    for (OrderApiDTO.LineRequest line : lines) {
      quantities.merge(line.optionId(), line.quantity(), (left, right) -> {
        int sum = Math.addExact(left, right);
        if (sum > 99) {
          throw new CommerceException(
              HttpStatus.BAD_REQUEST, "INVALID_QUANTITY", "동일 옵션의 주문 수량은 99개 이하여야 합니다.");
        }
        return sum;
      });
    }
    return quantities;
  }

  private int effectivePrice(ProductOption option, LocalDateTime now) {
    Sale sale = saleRepository.findByItemIdAndActiveTrue(option.getItem().getId()).orElse(null);
    if (sale != null
        && (sale.getStartDate() == null || !now.isBefore(sale.getStartDate()))
        && (sale.getEndDate() == null || now.isBefore(sale.getEndDate()))) {
      return sale.getDiscountedPrice();
    }
    return option.getItem().getPrice();
  }

  private java.util.Optional<Long> parseId(String identifier) {
    try {
      return java.util.Optional.of(Long.valueOf(identifier));
    } catch (NumberFormatException exception) {
      return java.util.Optional.empty();
    }
  }

  private String trimToNull(String value) {
    if (value == null || value.isBlank()) {
      return null;
    }
    return value.trim();
  }

  private CommerceException notFound(String message) {
    return new CommerceException(HttpStatus.NOT_FOUND, "NOT_FOUND", message);
  }
}
