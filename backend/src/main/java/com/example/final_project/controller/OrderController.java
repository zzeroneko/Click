package com.example.final_project.controller;

import com.example.final_project.DTO.OrderDTO;
import com.example.final_project.domain.OrderStatus;
import com.example.final_project.service.OrderService;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

  private final OrderService orderService;

  @GetMapping
  public ResponseEntity<List<OrderDTO>> getAllOrders() {
    return ResponseEntity.ok(orderService.getAllOrders());
  }

  @PutMapping("/{id}/status")
  public ResponseEntity<Void> updateStatus(@PathVariable Long id, @RequestBody OrderStatusUpdateRequest request) {
    orderService.updateOrderStatus(id, request.getStatus());
    return ResponseEntity.ok().build();
  }

  @PutMapping("/{id}/invoice")
  public ResponseEntity<Void> updateInvoice(@PathVariable Long id, @RequestBody OrderInvoiceUpdateRequest request) {
    orderService.updateOrderInvoiceNumber(id, request.getInvoiceNumber());
    return ResponseEntity.ok().build();
  }

  // 👇 내부 static 클래스로 정의된 요청 DTO
  @Getter
  @Setter
  @NoArgsConstructor
  public static class OrderStatusUpdateRequest {
    private OrderStatus status;
  }

  @Getter
  @Setter
  @NoArgsConstructor
  public static class OrderInvoiceUpdateRequest {
    private String invoiceNumber;
  }
}
