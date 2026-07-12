package com.example.final_project.controller;

import com.example.final_project.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/statistics")
public class StatisticsController {

  private final StatisticsService statisticsService;

  @GetMapping
  public ResponseEntity<Map<String, Object>> getStatistics(
      @RequestParam(required = false) String startDate,
      @RequestParam(required = false) String endDate) {

    return ResponseEntity.ok(statisticsService.getStatistics(startDate, endDate));
  }
}