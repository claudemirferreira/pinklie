package br.com.pinklie.application.dto;

import java.math.BigDecimal;

public record ConfirmWhatsAppOrderRequest(
        boolean paymentAlreadyReceived,
        BigDecimal shipping
) {
}
