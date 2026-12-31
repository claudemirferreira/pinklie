package br.com.pinklie.application.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record CustomerDetailResponse(
        UUID id,
        String name,
        String email,
        String whatsapp,
        String documentType,
        String document,
        List<Address> addresses,
        List<Order> orders
) {
    public record Address(
            UUID id,
            String cep,
            String street,
            String number,
            String neighborhood,
            String city,
            String state
    ) {
    }

    public record Order(
            String orderNumber,
            String status,
            String channel,
            BigDecimal total,
            OffsetDateTime createdAt
    ) {
    }
}
