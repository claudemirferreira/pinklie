package br.com.pinklie.application.dto;

import java.math.BigDecimal;

public record OrderPaymentView(
        String orderNumber,
        String status,
        BigDecimal total,
        boolean pixEnabled,
        boolean cardEnabled,
        boolean boletoEnabled,
        String publicKey,
        boolean sandbox,
        PaymentResponse payment
) {
}
