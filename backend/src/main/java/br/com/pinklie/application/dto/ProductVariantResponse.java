package br.com.pinklie.application.dto;

import java.util.UUID;

public record ProductVariantResponse(
        UUID id,
        String sku,
        String color,
        String size,
        int stock,
        boolean available
) {
}
