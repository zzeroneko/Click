package com.example.final_project.DTO;

import com.example.final_project.entity.QnA;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class QnADTO {
  private Long id;
  private String question;
  private String answer;
  private boolean answered;
  private LocalDateTime askedAt;
  private LocalDateTime answeredAt;

  public static QnADTO toDTO(QnA qna) {
    return QnADTO.builder()
        .id(qna.getId())
        .question(qna.getQuestion())
        .answer(qna.getAnswer())
        .answered(qna.isAnswered())
        .askedAt(qna.getCreated())        // ← createdDate를 askedAt으로
        .answeredAt(qna.getUpdated()) // ← lastModifiedDate를 answeredAt으로
        .build();
  }
}
