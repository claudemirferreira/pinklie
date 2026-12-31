package br.com.pinklie.application.dto;

public record ShippingQuoteRequest(
        String cep,
        String city,
        String state
) {
}
