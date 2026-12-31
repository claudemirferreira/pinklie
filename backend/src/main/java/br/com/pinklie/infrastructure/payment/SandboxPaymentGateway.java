package br.com.pinklie.infrastructure.payment;

import br.com.pinklie.domain.payment.GatewayCharge;
import br.com.pinklie.domain.payment.GatewayChargeRequest;
import br.com.pinklie.domain.payment.GatewayPayment;
import br.com.pinklie.domain.payment.PaymentGateway;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
@ConditionalOnProperty(name = "pinklie.payments.sandbox", havingValue = "true")
public class SandboxPaymentGateway implements PaymentGateway {

    private final Map<String, String> statuses = new ConcurrentHashMap<>();

    @Override
    public GatewayCharge create(GatewayChargeRequest request) {
        String externalId = "sandbox-" + UUID.randomUUID();
        String status = "PENDING";
        if ("CARD".equals(request.method())) {
            status = "tok_rejected".equals(request.cardToken()) ? "REJECTED" : "APPROVED";
        }
        statuses.put(externalId, status);
        String qr = "PIX".equals(request.method()) ? "00020126580014BR.GOV.BCB.PIX0136" + externalId : null;
        String line = "BOLETO".equals(request.method()) ? "23793.38128 60000.000003 00000.000400 1 843400000" + "55350" : null;
        return new GatewayCharge(
                externalId,
                status,
                qr,
                qr == null ? null : "cGl4LXNhbmRib3g=",
                line,
                request.expiresAt(),
                "{\"sandbox\":true,\"method\":\"" + request.method() + "\"}"
        );
    }

    @Override
    public GatewayPayment fetch(String externalId) {
        return new GatewayPayment(externalId, "APPROVED");
    }

    public void approve(String externalId) {
        statuses.put(externalId, "APPROVED");
    }
}
