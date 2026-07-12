package com.example.final_project.entity;

import com.example.final_project.domain.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.Getter;

@Getter
@Entity
public class QnA extends BaseTimeEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String question;

  private String answer;

  private boolean answered = false;

  public void answer(String answerText) {
    this.answer = answerText;
    this.answered = true;
  }

  public void markAsUnanswered() {
    this.answered = false;
    this.answer = null;
  }
}