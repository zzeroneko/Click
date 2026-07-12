package com.example.final_project.service;

import com.example.final_project.entity.Verification;
import com.example.final_project.repository.VerificationRepository;
import freemarker.template.Configuration;
import freemarker.template.Template;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.StringWriter;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class VerificationService {

  private final VerificationRepository verificationRepository;
  private final JavaMailSender mailSender;
  private final Configuration freemarkerConfig;

  /**
   * 이메일 인증 코드 전송
   */
  public void sendVerificationEmail(String email) throws Exception {
    String code = generateVerificationCode();
    LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(10);

    Verification verification = verificationRepository.findByEmail(email)
        .map(v -> {
          v.updateCode(code, expiresAt);
          return v;
        })
        .orElse(Verification.builder()
            .email(email)
            .code(code)
            .expiresAt(expiresAt)
            .verified(false)
            .build()
        );

    verificationRepository.save(verification);
    sendVerificationEmailTemplate(email, code);
  }

  /**
   * 이메일 인증 코드 검증
   */
  public void verifyCode(String email, String code) {
    Verification verification = verificationRepository.findByEmail(email)
        .orElseThrow(() -> new RuntimeException("인증 요청이 없습니다."));

    if (verification.isVerified()) {
      throw new RuntimeException("이미 인증 완료된 이메일입니다.");
    }

    if (verification.isExpired()) {
      throw new RuntimeException("인증 코드가 만료되었습니다.");
    }

    if (!verification.getCode().equals(code)) {
      throw new RuntimeException("인증 코드가 일치하지 않습니다.");
    }

    verification.markAsVerified();
    verificationRepository.save(verification);
  }

  /**
   * 만료되었거나 인증된 코드 자동 삭제
   */
  @Scheduled(fixedRate = 60 * 60 * 1000)
  @Transactional
  public void removeExpiredOrVerified() {
    verificationRepository.deleteByVerifiedTrueOrExpiresAtBefore(LocalDateTime.now());
  }

  // ==============================
  // 🔽 내부 유틸 메서드
  // ==============================

  private void sendVerificationEmailTemplate(String to, String code) throws Exception {
    String html = buildVerificationTemplate(code);

    MimeMessage message = mailSender.createMimeMessage();
    MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

    helper.setTo(to);
    helper.setSubject("ClickWeb 이메일 인증코드");
    helper.setText(html, true);

    mailSender.send(message);
  }

  private String buildVerificationTemplate(String code) throws Exception {
    Map<String, Object> model = Map.of("code", code);
    Template template = freemarkerConfig.getTemplate("email/verifymail.ftl");

    try (StringWriter writer = new StringWriter()) {
      template.process(model, writer);
      return writer.toString();
    }
  }

  private String generateVerificationCode() {
    return String.format("%06d", new Random().nextInt(1_000_000));
  }
}
