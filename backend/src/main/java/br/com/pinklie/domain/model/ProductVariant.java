package br.com.pinklie.domain.model;

import java.util.UUID;

public record ProductVariant(
        UUID id,
        String sku,
        String color,
        String size,
        int stock
) {
    public boolean available() {
        return stock > 0;
    }
}
