package com.example.final_project.service;

import com.example.final_project.domain.OrderStatus;
import com.example.final_project.exception.CommerceException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderStatusTransitionsTest {
  private final OrderStatusTransitions transitions = new OrderStatusTransitions();

  @Test
  void allowsNormalFulfilmentSequence() {
    assertThatCode(() -> transitions.requireAllowed(OrderStatus.PENDING, OrderStatus.PAID))
        .doesNotThrowAnyException();
    assertThatCode(() -> transitions.requireAllowed(OrderStatus.PAID, OrderStatus.SHIPPED))
        .doesNotThrowAnyException();
    assertThatCode(() -> transitions.requireAllowed(OrderStatus.SHIPPED, OrderStatus.DELIVERED))
        .doesNotThrowAnyException();
  }

  @Test
  void rejectsSkippedOrReverseTransitions() {
    assertThatThrownBy(() -> transitions.requireAllowed(OrderStatus.PENDING, OrderStatus.SHIPPED))
        .isInstanceOf(CommerceException.class);
    assertThatThrownBy(() -> transitions.requireAllowed(OrderStatus.DELIVERED, OrderStatus.PAID))
        .isInstanceOf(CommerceException.class);
  }
}
