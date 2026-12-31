package br.com.pinklie.domain.model;

import java.math.BigDecimal;
import java.util.UUID;

public record VariantOffer(
        UUID variantId,
        UUID productId,
        String productName,
        String slug,
        String color,
        String size,
        int stock,
        BigDecimal wholesalePrice,
        boolean productActive
) {
}
