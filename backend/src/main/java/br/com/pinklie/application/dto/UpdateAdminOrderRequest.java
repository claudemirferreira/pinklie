package br.com.pinklie.application.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record UpdateAdminOrderRequest(
        BigDecimal shipping,
        String paymentMethod,
        List<Item> items
) {
    public record Item(UUID id, int quantity) {
    }
}
