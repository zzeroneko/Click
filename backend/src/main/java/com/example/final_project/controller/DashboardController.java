package com.example.final_project.controller;

import com.example.final_project.repository.ItemRepository;
import com.example.final_project.repository.MemberRepository;
import com.example.final_project.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/dashboard")
public class DashboardController {

  private final OrderRepository orderRepository;
  private final MemberRepository memberRepository;
  private final ItemRepository itemRepository;

  @GetMapping("/stats")
  public ResponseEntity<Map<String, Object>> getStats() {
    Map<String, Object> stats = new HashMap<>();
    stats.put("totalOrders", orderRepository.count());
    stats.put("totalSales", orderRepository.sumAmount());
    stats.put("totalMembers", memberRepository.count());
    stats.put("totalProducts", itemRepository.count());
    return ResponseEntity.ok(stats);
  }
} 