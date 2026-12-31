package br.com.pinklie.application.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record CartItemResponse(
        UUID id,
        UUID variantId,
        String productName,
        String slug,
        String color,
        String size,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal lineTotal,
        int stock
) {
}
