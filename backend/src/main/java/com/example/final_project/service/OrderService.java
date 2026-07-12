package com.example.final_project.service;

import com.example.final_project.DTO.OrderDTO;
import com.example.final_project.domain.OrderStatus;
import com.example.final_project.entity.Order;
import com.example.final_project.repository.OrderRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

  private final OrderRepository orderRepository;
  private final OrderStatusTransitions orderStatusTransitions;

  public List<OrderDTO> getAllOrders() {
    return orderRepository.findAll().stream()
        .map(OrderDTO::toDTO)
        .toList();
  }

  /**
   * 최근 생성된 주문 5건을 조회합니다.
   */
  public List<OrderDTO> getRecentOrders() {
    return orderRepository.findTop5ByOrderByDateDesc().stream()
        .map(OrderDTO::toDTO)
        .toList();
  }

  /**
   * 주문 상태를 변경합니다.
   */
  @Transactional
  public void updateOrderStatus(Long id, OrderStatus newStatus) {
    Order order = orderRepository.findById(id)
        .orElseThrow(() -> new EntityNotFoundException("해당 주문을 찾을 수 없습니다. ID: " + id));

    orderStatusTransitions.requireAllowed(order.getStatus(), newStatus);
    order.updateStatus(newStatus);
    // 변경 감지(dirty checking)에 의해 자동 반영됨
  }

  /**
   * 주문의 송장 번호를 수정합니다.
   */
  @Transactional
  public void updateOrderInvoiceNumber(Long id, String invoiceNumber) {
    Order order = orderRepository.findById(id)
        .orElseThrow(() -> new EntityNotFoundException("해당 주문을 찾을 수 없습니다. ID: " + id));

    order.updateInvoiceNumber(invoiceNumber);
  }
}
