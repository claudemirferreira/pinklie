package br.com.pinklie.domain.model;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record Cart(
        UUID id,
        UUID userId,
        String anonymousToken,
        List<CartItem> items
) {
    public BigDecimal subtotal() {
        return items.stream()
                .map(CartItem::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
