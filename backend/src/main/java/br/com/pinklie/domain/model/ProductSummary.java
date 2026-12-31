package br.com.pinklie.domain.model;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductSummary(
        UUID id,
        String slug,
        String name,
        String code,
        BigDecimal wholesalePrice,
        String imageUrl,
        boolean available
) {
}
