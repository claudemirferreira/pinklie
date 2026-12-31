package br.com.pinklie.application.dto;

import java.math.BigDecimal;

public record ShippingQuoteResponse(
        boolean eligible,
        String city,
        BigDecimal shipping,
        int deadlineDays
) {
}
