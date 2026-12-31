package br.com.pinklie.application.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record AccountOrderSummaryResponse(
        String orderNumber,
        String status,
        String channel,
        BigDecimal total,
        OffsetDateTime createdAt
) {
}
