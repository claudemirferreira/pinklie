package br.com.pinklie.domain.payment;

public record GatewayPayment(
        String externalId,
        String status
) {
}
