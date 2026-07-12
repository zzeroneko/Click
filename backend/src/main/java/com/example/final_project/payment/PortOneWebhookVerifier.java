package com.example.final_project.payment;

import com.example.final_project.config.PortOneProperties;
import com.example.final_project.exception.CommerceException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;

@Component
public class PortOneWebhookVerifier {
  private static final String HMAC_SHA256 = "HmacSHA256";

  private final PortOneProperties properties;
  private final ObjectMapper objectMapper;

  public PortOneWebhookVerifier(PortOneProperties properties, ObjectMapper objectMapper) {
    this.properties = properties;
    this.objectMapper = objectMapper;
  }

  public VerifiedWebhook verify(
      String rawBody,
      String webhookId,
      String webhookTimestamp,
      String webhookSignature
  ) {
    requireWebhookConfiguration();
    if (!hasText(rawBody)
        || !hasText(webhookId)
        || !hasText(webhookTimestamp)
        || !hasText(webhookSignature)) {
      throw invalidWebhook("필수 PortOne 웹훅 서명 정보가 없습니다.", null);
    }

    long timestamp;
    try {
      timestamp = Long.parseLong(webhookTimestamp);
    } catch (NumberFormatException exception) {
      throw invalidWebhook("PortOne 웹훅 timestamp가 올바르지 않습니다.", exception);
    }
    long age = Math.abs(Instant.now().getEpochSecond() - timestamp);
    if (age > properties.getWebhookTolerance().toSeconds()) {
      throw invalidWebhook("PortOne 웹훅 timestamp 허용 시간을 초과했습니다.", null);
    }

    byte[] expected = sign("%s.%s.%s".formatted(webhookId, webhookTimestamp, rawBody));
    if (!containsValidSignature(webhookSignature, expected)) {
      throw invalidWebhook("PortOne 웹훅 서명이 올바르지 않습니다.", null);
    }

    try {
      JsonNode payload = objectMapper.readTree(rawBody);
      return new VerifiedWebhook(
          payload.path("type").asText(),
          payload.path("data").path("paymentId").asText(null)
      );
    } catch (JsonProcessingException exception) {
      throw invalidWebhook("PortOne 웹훅 JSON이 올바르지 않습니다.", exception);
    }
  }

  private byte[] sign(String content) {
    try {
      Mac mac = Mac.getInstance(HMAC_SHA256);
      mac.init(new SecretKeySpec(secretBytes(), HMAC_SHA256));
      return mac.doFinal(content.getBytes(StandardCharsets.UTF_8));
    } catch (GeneralSecurityException | IllegalArgumentException exception) {
      throw invalidWebhook("PortOne 웹훅 secret 설정이 올바르지 않습니다.", exception);
    }
  }

  private byte[] secretBytes() {
    String secret = properties.getWebhookSecret();
    if (secret.startsWith("whsec_")) {
      return Base64.getDecoder().decode(secret.substring("whsec_".length()));
    }
    return secret.getBytes(StandardCharsets.UTF_8);
  }

  private boolean containsValidSignature(String signatureHeader, byte[] expected) {
    for (String candidate : signatureHeader.trim().split("\\s+")) {
      String[] parts = candidate.split(",", 2);
      if (parts.length != 2 || !"v1".equals(parts[0])) {
        continue;
      }
      try {
        if (MessageDigest.isEqual(expected, Base64.getDecoder().decode(parts[1]))) {
          return true;
        }
      } catch (IllegalArgumentException ignored) {
        // Continue checking signatures during secret rotation.
      }
    }
    return false;
  }

  private void requireWebhookConfiguration() {
    if (!hasText(properties.getWebhookSecret())) {
      throw new CommerceException(
          HttpStatus.SERVICE_UNAVAILABLE,
          "PORTONE_WEBHOOK_NOT_CONFIGURED",
          "PortOne webhook secret이 설정되지 않았습니다."
      );
    }
  }

  private CommerceException invalidWebhook(String message, Throwable cause) {
    return new CommerceException(HttpStatus.BAD_REQUEST, "INVALID_WEBHOOK", message, cause);
  }

  private boolean hasText(String value) {
    return value != null && !value.isBlank();
  }

  public record VerifiedWebhook(String type, String paymentId) {
    public boolean isPaidTransaction() {
      return "Transaction.Paid".equals(type) && paymentId != null && !paymentId.isBlank();
    }
  }
}
