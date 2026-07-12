package com.example.final_project.entity;

import com.example.final_project.domain.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Entity
public class Notice extends BaseTimeEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String title;

  @Column(columnDefinition = "TEXT")
  private String content;

  private String imageUrl;

  private Boolean isPopup = false;

  private LocalDateTime popupStart;

  private LocalDateTime popupEnd;

  private LocalDateTime createdAt = LocalDateTime.now();

  @Builder
  public void update(Notice notice) {
    this.title = notice.getTitle();
    this.content = notice.getContent();
    this.imageUrl = notice.getImageUrl();
    this.isPopup = notice.getIsPopup();
    this.popupStart = notice.getPopupStart();
    this.popupEnd = notice.getPopupEnd();
  }
}
