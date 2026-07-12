package com.example.final_project.repository;

import com.example.final_project.entity.Notice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface NoticeRepository extends JpaRepository<Notice, Long> {
  List<Notice> findByIsPopupTrueAndPopupStartLessThanEqualAndPopupEndGreaterThanEqual(LocalDateTime now1, LocalDateTime now2);
}