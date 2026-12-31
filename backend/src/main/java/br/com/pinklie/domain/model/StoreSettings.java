package br.com.pinklie.domain.model;

import java.math.BigDecimal;

public record StoreSettings(
        BigDecimal minOrder,
        BigDecimal manausShipping,
        int manausDeadlineDays,
        String whatsappNumber,
        boolean pixEnabled,
        boolean cardEnabled,
        boolean boletoEnabled
) {
}
