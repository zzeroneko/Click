package com.example.final_project.controller;

import com.example.final_project.DTO.OrderApiDTO;
import com.example.final_project.entity.Member;
import com.example.final_project.payment.PortOneWebhookVerifier;
import com.example.final_project.service.PaymentVerificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class PaymentController {
  private final PaymentVerificationService paymentVerificationService;
  private final PortOneWebhookVerifier webhookVerifier;

  @PostMapping("/api/payment/verify")
  public OrderApiDTO.PaymentResponse verify(
      @AuthenticationPrincipal Member member,
      @Valid @RequestBody OrderApiDTO.VerifyRequest request
  ) {
    return paymentVerificationService.verifyForMember(request.paymentId(), member.getId());
  }

  @PostMapping("/api/payments/portone/webhook")
  public ResponseEntity<?> webhook(
      @RequestBody String rawBody,
      @RequestHeader("webhook-id") String webhookId,
      @RequestHeader("webhook-timestamp") String webhookTimestamp,
      @RequestHeader("webhook-signature") String webhookSignature
  ) {
    PortOneWebhookVerifier.VerifiedWebhook webhook =
        webhookVerifier.verify(rawBody, webhookId, webhookTimestamp, webhookSignature);
    if (!webhook.isPaidTransaction()) {
      return ResponseEntity.accepted().build();
    }
    return ResponseEntity.ok(
        paymentVerificationService.verifyWebhookPayment(webhook.paymentId()));
  }
}
