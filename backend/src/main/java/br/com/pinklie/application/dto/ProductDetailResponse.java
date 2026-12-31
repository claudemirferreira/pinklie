package br.com.pinklie.application.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record ProductDetailResponse(
        UUID id,
        String slug,
        String name,
        String code,
        String description,
        BigDecimal wholesalePrice,
        List<String> images,
        List<ProductVariantResponse> variants
) {
}
