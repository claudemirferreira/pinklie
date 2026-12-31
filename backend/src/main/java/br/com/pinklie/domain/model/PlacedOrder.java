package br.com.pinklie.domain.model;

import java.math.BigDecimal;
import java.util.UUID;

public record PlacedOrder(
        UUID id,
        String orderNumber,
        String status,
        BigDecimal subtotal,
        BigDecimal shipping,
        BigDecimal total
) {
}
