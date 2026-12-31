package br.com.pinklie.application.dto;

import java.math.BigDecimal;
import java.util.List;

public record StoreRulesResponse(
        boolean publicWholesalePrice,
        boolean acceptsCpf,
        boolean acceptsCnpj,
        boolean immediatePurchase,
        BigDecimal minOrder,
        String deliveryCity,
        List<String> paymentMethods,
        List<String> orderChannels
) {
}
