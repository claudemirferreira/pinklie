package br.com.pinklie.application.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record AccountOrderDetailResponse(
        String orderNumber,
        String status,
        String channel,
        BigDecimal subtotal,
        BigDecimal shipping,
        BigDecimal total,
        String paymentMethod,
        String paymentStatus,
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
            String productName,
            String color,
            String size,
            int quantity,
            BigDecimal unitPrice
    ) {
    }
}
