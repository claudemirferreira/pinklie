package br.com.pinklie.application.dto;

import java.math.BigDecimal;

public record StoreSettingsResponse(
        BigDecimal minOrder,
        BigDecimal manausShipping,
        int manausDeadlineDays,
        String whatsappNumber,
        boolean pixEnabled,
        boolean cardEnabled,
        boolean boletoEnabled
) {
}
