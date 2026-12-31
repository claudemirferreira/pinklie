package br.com.pinklie.application.dto;

import jakarta.validation.constraints.NotBlank;

public record CreatePaymentRequest(
        @NotBlank String orderNumber,
        @NotBlank String method,
        String cardToken,
        String paymentMethodId,
        Integer installments
) {
}
