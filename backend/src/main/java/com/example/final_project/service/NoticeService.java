package com.example.final_project.service;

import com.example.final_project.entity.Notice;
import com.example.final_project.repository.NoticeRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NoticeService {
  private final NoticeRepository repository;

  public NoticeService(NoticeRepository repository) {
    this.repository = repository;
  }

  public List<Notice> getAllNotices() {
    return repository.findAll();
  }

  public Notice createNotice(Notice notice) {
    return repository.save(notice);
  }

  public List<Notice> getActivePopups() {
    LocalDateTime now = LocalDateTime.now();
    return repository.findByIsPopupTrueAndPopupStartLessThanEqualAndPopupEndGreaterThanEqual(now, now);
  }

  public void deleteNotice(Long id) {
    repository.deleteById(id);
  }

  public Notice updateNotice(Long id, Notice updatedNotice) {
    Notice notice = repository.findById(id).orElseThrow();
    notice.update(updatedNotice);
    return repository.save(notice);
  }
}
