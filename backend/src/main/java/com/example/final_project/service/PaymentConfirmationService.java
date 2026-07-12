package com.example.final_project.service;

import com.example.final_project.DTO.OrderApiDTO;
import com.example.final_project.domain.OrderStatus;
import com.example.final_project.domain.ProductOptionId;
import com.example.final_project.entity.Order;
import com.example.final_project.entity.OrderItem;
import com.example.final_project.entity.ProductOption;
import com.example.final_project.exception.CommerceException;
import com.example.final_project.payment.PortOnePaymentClient;
import com.example.final_project.repository.OrderRepository;
import com.example.final_project.repository.ProductOptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PaymentConfirmationService {
  private final OrderRepository orderRepository;
  private final ProductOptionRepository productOptionRepository;
  private final OrderStatusTransitions orderStatusTransitions;

  @Transactional
  public OrderApiDTO.PaymentResponse confirm(
      PortOnePaymentClient.VerifiedPayment payment,
      Long memberId
  ) {
    Order order = orderRepository.findByPaymentIdForUpdate(payment.paymentId())
        .orElseThrow(() -> new CommerceException(
            HttpStatus.NOT_FOUND, "ORDER_NOT_FOUND", "결제에 해당하는 주문을 찾을 수 없습니다."));

    if (memberId != null && !order.getMember().getId().equals(memberId)) {
      throw new CommerceException(
          HttpStatus.NOT_FOUND, "ORDER_NOT_FOUND", "결제에 해당하는 주문을 찾을 수 없습니다.");
    }
    if (!"PAID".equals(payment.status())) {
      throw new CommerceException(
          HttpStatus.CONFLICT, "PAYMENT_NOT_PAID", "PortOne에서 결제 완료 상태를 확인하지 못했습니다.");
    }
    String currency = payment.currency() == null ? "" : payment.currency();
    if (!"KRW".equals(currency) && !"CURRENCY_KRW".equals(currency)) {
      throw new CommerceException(
          HttpStatus.CONFLICT, "PAYMENT_CURRENCY_MISMATCH", "결제 통화가 주문 통화와 일치하지 않습니다.");
    }
    if (payment.totalAmount() != order.getAmount()) {
      throw new CommerceException(
          HttpStatus.CONFLICT, "PAYMENT_AMOUNT_MISMATCH", "결제 금액이 주문 금액과 일치하지 않습니다.");
    }

    if (order.getStatus() == OrderStatus.PAID
        || order.getStatus() == OrderStatus.SHIPPED
        || order.getStatus() == OrderStatus.DELIVERED) {
      return response(order, true);
    }
    if (order.getStatus() != OrderStatus.PENDING) {
      throw new CommerceException(
          HttpStatus.CONFLICT, "ORDER_NOT_PAYABLE", "현재 상태의 주문은 결제 확정할 수 없습니다.");
    }

    Map<ProductOptionId, Integer> requiredStock = new LinkedHashMap<>();
    for (OrderItem orderItem : order.getOrderItems()) {
      requiredStock.merge(
          orderItem.getProductOption().getId(),
          orderItem.getQuantity(),
          Math::addExact
      );
    }

    Map<ProductOptionId, ProductOption> lockedOptions = new LinkedHashMap<>();
    requiredStock.keySet().stream()
        .sorted(Comparator
            .comparing(ProductOptionId::getItemId)
            .thenComparing(ProductOptionId::getColorId)
            .thenComparing(ProductOptionId::getSizeId))
        .forEach(id -> lockedOptions.put(id, productOptionRepository.findByIdForUpdate(id)
            .orElseThrow(() -> new CommerceException(
                HttpStatus.CONFLICT,
                "PRODUCT_OPTION_UNAVAILABLE",
                "주문한 상품 옵션을 더 이상 구매할 수 없습니다."
            ))));

    for (Map.Entry<ProductOptionId, Integer> required : requiredStock.entrySet()) {
      if (lockedOptions.get(required.getKey()).getStock() < required.getValue()) {
        throw new CommerceException(
            HttpStatus.CONFLICT, "INSUFFICIENT_STOCK", "결제 확정 시점에 상품 재고가 부족합니다.");
      }
    }
    for (Map.Entry<ProductOptionId, Integer> required : requiredStock.entrySet()) {
      lockedOptions.get(required.getKey()).decreaseStock(required.getValue());
    }

    orderStatusTransitions.requireAllowed(order.getStatus(), OrderStatus.PAID);
    order.updateStatus(OrderStatus.PAID);
    return response(order, false);
  }

  private OrderApiDTO.PaymentResponse response(Order order, boolean alreadyConfirmed) {
    return new OrderApiDTO.PaymentResponse(
        order.getPaymentId(),
        order.getStatus(),
        order.getAmount(),
        alreadyConfirmed
    );
  }
}
