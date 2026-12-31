package br.com.pinklie.application.dto;

import java.math.BigDecimal;

public record CheckoutResponse(
        String orderNumber,
        String status,
        BigDecimal subtotal,
        BigDecimal shipping,
        BigDecimal total
) {
}
