package br.com.pinklie.application.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record CartResponse(
        UUID id,
        String cartToken,
        List<CartItemResponse> items,
        BigDecimal subtotal,
        BigDecimal minOrder,
        BigDecimal missingToMinOrder,
        boolean minOrderReached
) {
}
