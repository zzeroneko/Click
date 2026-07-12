package com.example.final_project.service;

import com.example.final_project.domain.OrderStatus;
import com.example.final_project.exception.CommerceException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

@Component
public class OrderStatusTransitions {
  private static final Map<OrderStatus, Set<OrderStatus>> ALLOWED = allowedTransitions();

  public void requireAllowed(OrderStatus current, OrderStatus target) {
    if (current == null || target == null) {
      throw new CommerceException(
          HttpStatus.BAD_REQUEST, "INVALID_ORDER_STATUS", "주문 상태는 필수입니다.");
    }
    if (current == target) {
      return;
    }
    if (!ALLOWED.getOrDefault(current, Set.of()).contains(target)) {
      throw new CommerceException(
          HttpStatus.CONFLICT,
          "INVALID_ORDER_STATUS_TRANSITION",
          "허용되지 않은 주문 상태 변경입니다: %s -> %s".formatted(current, target)
      );
    }
  }

  public boolean canTransition(OrderStatus current, OrderStatus target) {
    return current == target || ALLOWED.getOrDefault(current, Set.of()).contains(target);
  }

  private static Map<OrderStatus, Set<OrderStatus>> allowedTransitions() {
    Map<OrderStatus, Set<OrderStatus>> transitions = new EnumMap<>(OrderStatus.class);
    transitions.put(OrderStatus.PENDING, EnumSet.of(OrderStatus.PAID, OrderStatus.CANCELLED));
    transitions.put(OrderStatus.PAID, EnumSet.of(OrderStatus.SHIPPED, OrderStatus.CANCELLED));
    transitions.put(OrderStatus.SHIPPED, EnumSet.of(OrderStatus.DELIVERED));
    transitions.put(OrderStatus.DELIVERED, EnumSet.noneOf(OrderStatus.class));
    transitions.put(OrderStatus.CANCELLED, EnumSet.noneOf(OrderStatus.class));
    return Map.copyOf(transitions);
  }
}
