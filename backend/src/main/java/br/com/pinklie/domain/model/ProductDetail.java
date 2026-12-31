package br.com.pinklie.domain.model;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record ProductDetail(
        UUID id,
        String slug,
        String name,
        String code,
        String description,
        BigDecimal wholesalePrice,
        List<String> images,
        List<ProductVariant> variants
) {
}
