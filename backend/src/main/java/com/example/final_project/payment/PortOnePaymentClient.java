package com.example.final_project.payment;

import com.example.final_project.config.PortOneProperties;
import com.example.final_project.exception.CommerceException;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class PortOnePaymentClient {
  private final PortOneProperties properties;
  private final RestClient restClient;

  public PortOnePaymentClient(PortOneProperties properties, RestClient.Builder restClientBuilder) {
    this.properties = properties;
    this.restClient = restClientBuilder.baseUrl(properties.getApiBaseUrl()).build();
  }

  public VerifiedPayment getPayment(String paymentId) {
    requireApiConfiguration();
    try {
      JsonNode body = restClient.get()
          .uri("/payments/{paymentId}", paymentId)
          .header(HttpHeaders.AUTHORIZATION, "PortOne " + properties.getApiSecret())
          .retrieve()
          .body(JsonNode.class);
      if (body == null) {
        throw upstreamError("PortOne 결제 조회 응답이 비어 있습니다.", null);
      }

      String returnedPaymentId = body.path("id").asText();
      JsonNode totalNode = body.path("amount").path("total");
      if (!paymentId.equals(returnedPaymentId) || !totalNode.isIntegralNumber()) {
        throw upstreamError("PortOne 결제 조회 응답 형식이 올바르지 않습니다.", null);
      }
      long totalAmount = totalNode.longValue();
      String storeId = body.path("storeId").asText();
      if (hasText(properties.getStoreId()) && !properties.getStoreId().equals(storeId)) {
        throw new CommerceException(
            HttpStatus.CONFLICT,
            "PAYMENT_STORE_MISMATCH",
            "결제가 이 상점에서 생성되지 않았습니다."
        );
      }

      return new VerifiedPayment(
          returnedPaymentId,
          body.path("status").asText(),
          totalAmount,
          body.path("currency").asText()
      );
    } catch (CommerceException exception) {
      throw exception;
    } catch (RestClientException exception) {
      throw upstreamError("PortOne 결제 정보를 조회하지 못했습니다.", exception);
    }
  }

  private void requireApiConfiguration() {
    if (!hasText(properties.getApiSecret())) {
      throw new CommerceException(
          HttpStatus.SERVICE_UNAVAILABLE,
          "PORTONE_NOT_CONFIGURED",
          "PortOne API secret이 설정되지 않았습니다."
      );
    }
  }

  private CommerceException upstreamError(String message, Throwable cause) {
    return new CommerceException(HttpStatus.BAD_GATEWAY, "PORTONE_UPSTREAM_ERROR", message, cause);
  }

  private boolean hasText(String value) {
    return value != null && !value.isBlank();
  }

  public record VerifiedPayment(
      String paymentId,
      String status,
      long totalAmount,
      String currency
  ) {
  }
}
