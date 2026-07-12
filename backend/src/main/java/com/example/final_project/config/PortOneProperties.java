package com.example.final_project.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
@ConfigurationProperties(prefix = "portone")
public class PortOneProperties {
  private String apiSecret;
  private String webhookSecret;
  private String storeId;
  private String apiBaseUrl = "https://api.portone.io";
  private Duration webhookTolerance = Duration.ofMinutes(5);

  public String getApiSecret() {
    return apiSecret;
  }

  public void setApiSecret(String apiSecret) {
    this.apiSecret = apiSecret;
  }

  public String getWebhookSecret() {
    return webhookSecret;
  }

  public void setWebhookSecret(String webhookSecret) {
    this.webhookSecret = webhookSecret;
  }

  public String getStoreId() {
    return storeId;
  }

  public void setStoreId(String storeId) {
    this.storeId = storeId;
  }

  public String getApiBaseUrl() {
    return apiBaseUrl;
  }

  public void setApiBaseUrl(String apiBaseUrl) {
    this.apiBaseUrl = apiBaseUrl;
  }

  public Duration getWebhookTolerance() {
    return webhookTolerance;
  }

  public void setWebhookTolerance(Duration webhookTolerance) {
    this.webhookTolerance = webhookTolerance;
  }
}
