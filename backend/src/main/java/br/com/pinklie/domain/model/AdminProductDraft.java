package br.com.pinklie.domain.model;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record AdminProductDraft(
        UUID categoryId,
        String name,
        String slug,
        String code,
        String description,
        BigDecimal wholesalePrice,
        boolean active,
        List<String> imageUrls,
        List<VariantDraft> variants
) {
    public record VariantDraft(
            UUID id,
            String sku,
            String color,
            String size,
            int stock
    ) {
    }
}
