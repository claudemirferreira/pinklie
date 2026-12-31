package br.com.pinklie.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record StoreOrder(
        UUID id,
        String orderNumber,
        UUID userId,
        String status,
        BigDecimal total,
        OffsetDateTime createdAt,
        String cep,
        String street,
        String number,
        String neighborhood,
        String city,
        String state,
        OffsetDateTime awaitingPaymentAt,
        List<OrderLine> items
) {
    public record OrderLine(UUID variantId, int quantity) {
    }
}
