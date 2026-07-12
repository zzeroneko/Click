package com.example.final_project.security;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class SecurityTestController {

  @GetMapping("/api/items/1")
  String catalog() {
    return "catalog";
  }

  @GetMapping("/api/orders/current")
  String orders() {
    return "orders";
  }

  @GetMapping("/api/admin/status")
  String admin() {
    return "admin";
  }

  @GetMapping("/orders")
  String scatteredAdmin() {
    return "admin-orders";
  }

  @PostMapping("/qna")
  String question() {
    return "question";
  }
}
