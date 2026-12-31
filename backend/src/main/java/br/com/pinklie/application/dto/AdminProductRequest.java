package br.com.pinklie.application.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record AdminProductRequest(
        UUID categoryId,
        String name,
        String slug,
        String code,
        String description,
        BigDecimal wholesalePrice,
        Boolean active,
        List<String> imageUrls,
        List<Variant> variants
) {
    public record Variant(
            UUID id,
            String sku,
            String color,
            String size,
            Integer stock
    ) {
    }
}
