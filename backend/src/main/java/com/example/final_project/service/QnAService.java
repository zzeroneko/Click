package com.example.final_project.service;

import com.example.final_project.DTO.QnADTO;
import com.example.final_project.entity.QnA;
import com.example.final_project.repository.QnaRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class QnAService {

  private final QnaRepository qnaRepository;

  public QnAService(QnaRepository qnaRepository) {
    this.qnaRepository = qnaRepository;
  }

  public QnADTO submitQuestion(QnA qna) {
    qna.markAsUnanswered(); // answered = false, answer = null
    QnA saved = qnaRepository.save(qna);
    return QnADTO.toDTO(saved); // createdDate → askedAt 으로 매핑됨
  }

  public List<QnA> getAll() {
    return qnaRepository.findAll();
  }

  public List<QnA> getUnanswered() {
    return qnaRepository.findByAnsweredFalse();
  }

  @Transactional
  public QnA answer(Long id, String answer) {
    QnA qna = qnaRepository.findById(id)
        .orElseThrow(() -> new EntityNotFoundException("QnA not found. ID: " + id));
    qna.answer(answer); // ✅ 캡슐화된 도메인 메서드 호출
    return qna; // 변경감지로 자동 저장
  }

  public void delete(Long id) {
    qnaRepository.deleteById(id);
  }
}
