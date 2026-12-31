package br.com.pinklie.application.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record AdminOrderResponse(
        UUID id,
        String orderNumber,
        UUID userId,
        String status,
        String channel,
        String customerName,
        String customerWhatsapp,
        BigDecimal subtotal,
        BigDecimal shipping,
        BigDecimal total,
        String paymentMethod,
        String cep,
        String street,
        String number,
        String neighborhood,
        String city,
        String state,
        OffsetDateTime createdAt,
        List<Item> items
) {
    public record Item(
            UUID id,
            UUID variantId,
            String productName,
            String color,
            String size,
            int quantity,
            BigDecimal unitPrice,
            int stock
    ) {
    }
}
