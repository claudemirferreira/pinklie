package br.com.pinklie.domain.payment;

public interface PaymentGateway {

    GatewayCharge create(GatewayChargeRequest request);

    GatewayPayment fetch(String externalId);
}
