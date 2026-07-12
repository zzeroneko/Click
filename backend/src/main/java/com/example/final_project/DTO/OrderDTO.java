package com.example.final_project.DTO;

import com.example.final_project.domain.OrderStatus;
import com.example.final_project.entity.Address;
import com.example.final_project.entity.Order;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Builder
public class OrderDTO {
  private Long id;
  private String customer;
  private LocalDate date;
  private OrderStatus status;
  private String invoiceNumber;
  private Address address;

  public static OrderDTO toDTO(Order order) {
    return OrderDTO.builder()
        .id(order.getId())
        .customer(order.getCustomer())
        .date(order.getCreatedDate())
        .status(order.getStatus())
        .invoiceNumber(order.getInvoiceNumber())
        .address(order.getAddress())
        .build();
  }
}
