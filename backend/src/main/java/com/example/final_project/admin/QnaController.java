package com.example.final_project.admin;

import com.example.final_project.DTO.QnADTO;
import com.example.final_project.entity.QnA;
import com.example.final_project.service.QnAService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/qna")
public class QnaController {

  private final QnAService qnaService;

  public QnaController(QnAService qnaService) {
    this.qnaService = qnaService;
  }

  @PostMapping
  public QnADTO submitQuestion(@RequestBody QnA qna) {
    return qnaService.submitQuestion(qna);
  }

  @GetMapping
  public List<QnA> getAllQna() {
    return qnaService.getAll();
  }

  @GetMapping("/unanswered")
  public List<QnA> getUnanswered() {
    return qnaService.getUnanswered();
  }

  @PutMapping("/{id}/answer")
  public QnA answerQuestion(@PathVariable Long id, @RequestBody String answer) {
    return qnaService.answer(id, answer);
  }

  @DeleteMapping("/{id}")
  public void deleteQna(@PathVariable Long id) {
    qnaService.delete(id);
  }
}
