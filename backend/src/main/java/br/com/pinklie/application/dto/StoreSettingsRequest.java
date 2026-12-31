package br.com.pinklie.application.dto;

import java.math.BigDecimal;

public record StoreSettingsRequest(
        BigDecimal minOrder,
        BigDecimal manausShipping,
        Integer manausDeadlineDays,
        String whatsappNumber,
        Boolean pixEnabled,
        Boolean cardEnabled,
        Boolean boletoEnabled
) {
}
