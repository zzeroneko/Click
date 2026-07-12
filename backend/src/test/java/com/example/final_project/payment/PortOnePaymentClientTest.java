package com.example.final_project.payment;

import com.example.final_project.config.PortOneProperties;
import com.example.final_project.exception.CommerceException;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PortOnePaymentClientTest {
  @Test
  void missingSecretFailsAtPaymentTimeWithClearConfigurationError() {
    PortOnePaymentClient client =
        new PortOnePaymentClient(new PortOneProperties(), RestClient.builder());

    assertThatThrownBy(() -> client.getPayment("order-1"))
        .isInstanceOf(CommerceException.class)
        .satisfies(exception -> {
          CommerceException commerceException = (CommerceException) exception;
          org.assertj.core.api.Assertions.assertThat(commerceException.getCode())
              .isEqualTo("PORTONE_NOT_CONFIGURED");
          org.assertj.core.api.Assertions.assertThat(commerceException.getStatus().value())
              .isEqualTo(503);
        });
  }
}
