package br.com.pinklie.domain.model;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record AdminProduct(
        UUID id,
        UUID categoryId,
        String categoryName,
        String name,
        String slug,
        String code,
        String description,
        BigDecimal wholesalePrice,
        boolean active,
        List<String> images,
        List<Variant> variants
) {
    public record Variant(
            UUID id,
            String sku,
            String color,
            String size,
            int stock
    ) {
    }
}
