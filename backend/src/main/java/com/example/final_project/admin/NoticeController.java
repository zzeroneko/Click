package com.example.final_project.admin;

import com.example.final_project.entity.Notice;
import com.example.final_project.service.NoticeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notice")
@RequiredArgsConstructor
public class NoticeController {
  private final NoticeService service;

  @GetMapping
  public List<Notice> getAll() {
    return service.getAllNotices();
  }

  @GetMapping("/popup")
  public List<Notice> getPopups() {
    return service.getActivePopups();
  }

  @PostMapping
  public Notice create(@RequestBody Notice notice) {
    return service.createNotice(notice);
  }

  @PutMapping("/{id}")
  public Notice update(@PathVariable Long id, @RequestBody Notice notice) {
    return service.updateNotice(id, notice);
  }

  @DeleteMapping("/{id}")
  public void delete(@PathVariable Long id) {
    service.deleteNotice(id);
  }
}