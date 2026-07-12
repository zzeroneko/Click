package com.example.final_project.service;

import com.example.final_project.DTO.OrderApiDTO;
import com.example.final_project.exception.CommerceException;
import com.example.final_project.payment.PortOnePaymentClient;
import com.example.final_project.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PaymentVerificationService {
  private final OrderRepository orderRepository;
  private final PortOnePaymentClient portOnePaymentClient;
  private final PaymentConfirmationService paymentConfirmationService;

  @Transactional(readOnly = true)
  public void requireOwnership(String paymentId, Long memberId) {
    if (orderRepository.findByPaymentIdAndMemberId(paymentId, memberId).isEmpty()) {
      throw new CommerceException(
          HttpStatus.NOT_FOUND, "ORDER_NOT_FOUND", "결제에 해당하는 주문을 찾을 수 없습니다.");
    }
  }

  public OrderApiDTO.PaymentResponse verifyForMember(String paymentId, Long memberId) {
    requireOwnership(paymentId, memberId);
    PortOnePaymentClient.VerifiedPayment payment = portOnePaymentClient.getPayment(paymentId);
    return paymentConfirmationService.confirm(payment, memberId);
  }

  public OrderApiDTO.PaymentResponse verifyWebhookPayment(String paymentId) {
    PortOnePaymentClient.VerifiedPayment payment = portOnePaymentClient.getPayment(paymentId);
    return paymentConfirmationService.confirm(payment, null);
  }
}
