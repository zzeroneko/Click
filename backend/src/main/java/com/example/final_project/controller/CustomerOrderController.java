package com.example.final_project.controller;

import com.example.final_project.DTO.OrderApiDTO;
import com.example.final_project.entity.Member;
import com.example.final_project.service.CustomerOrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class CustomerOrderController {
  private final CustomerOrderService customerOrderService;

  @PostMapping
  public ResponseEntity<OrderApiDTO.Response> create(
      @AuthenticationPrincipal Member member,
      @Valid @RequestBody OrderApiDTO.CreateRequest request
  ) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(customerOrderService.create(member.getId(), request));
  }

  @GetMapping
  public List<OrderApiDTO.Response> list(@AuthenticationPrincipal Member member) {
    return customerOrderService.list(member.getId());
  }

  @GetMapping("/{identifier}")
  public OrderApiDTO.Response detail(
      @AuthenticationPrincipal Member member,
      @PathVariable String identifier
  ) {
    return customerOrderService.detail(member.getId(), identifier);
  }
}
