package com.example.final_project.service;

import com.example.final_project.repository.ItemRepository;
import com.example.final_project.repository.MemberRepository;
import com.example.final_project.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StatisticsService {

  private final ItemRepository itemRepository;
  private final OrderRepository orderRepository;
  private final MemberRepository memberRepository;

  private static List<Map<String, Object>> toMapList(List<Object[]> rawData, String key1, String key2) {
    List<Map<String, Object>> result = new ArrayList<>();
    for (Object[] row : rawData) {
      result.add(Map.of(key1, row[0], key2, row[1]));
    }
    return result;
  }

  public Map<String, Object> getStatistics(String startDate, String endDate) {
    Map<String, Object> stats = new LinkedHashMap<>();

    stats.put("totalOrders", orderRepository.count());
    stats.put("totalSales", orderRepository.sumAmount());
    stats.put("totalMembers", memberRepository.count());
    stats.put("totalProducts", itemRepository.count());
    stats.put("todaySales", orderRepository.sumTodaySales(LocalDate.now()));

    stats.put("monthlySales", toMapList(orderRepository.findMonthlySales(), "month", "amount"));
    stats.put("joinTrend", toMapList(memberRepository.findMonthlyJoinTrend(), "month", "count"));
    stats.put("ageDistribution", toMapList(memberRepository.findAgeDistribution(), "ageGroup", "count"));

    return stats;
  }
}