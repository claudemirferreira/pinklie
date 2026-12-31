package br.com.pinklie.domain.model;

import java.math.BigDecimal;
import java.util.UUID;

public record CartItem(
        UUID id,
        UUID variantId,
        String productName,
        String slug,
        String color,
        String size,
        int quantity,
        BigDecimal unitPrice,
        int stock
) {
    public BigDecimal lineTotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
