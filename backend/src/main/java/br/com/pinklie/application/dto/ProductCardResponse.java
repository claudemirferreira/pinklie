package br.com.pinklie.application.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductCardResponse(
        UUID id,
        String slug,
        String name,
        String code,
        BigDecimal wholesalePrice,
        String imageUrl,
        boolean available
) {
}
