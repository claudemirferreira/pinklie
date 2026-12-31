package br.com.pinklie.domain.payment;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record GatewayChargeRequest(
        String method,
        BigDecimal amount,
        String orderNumber,
        String payerEmail,
        String payerName,
        String documentType,
        String document,
        String cep,
        String street,
        String number,
        String neighborhood,
        String city,
        String state,
        String cardToken,
        String paymentMethodId,
        Integer installments,
        OffsetDateTime expiresAt
) {
}
