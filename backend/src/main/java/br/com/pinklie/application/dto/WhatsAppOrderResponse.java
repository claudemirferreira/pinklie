package br.com.pinklie.application.dto;

public record WhatsAppOrderResponse(
        String orderNumber,
        String status,
        String whatsappUrl
) {
}
