package br.com.pinklie.infrastructure.payment;

import br.com.pinklie.application.exception.InvalidWebhookException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

@Component
public class MercadoPagoWebhookVerifier {

    private final String secret;
    private final boolean sandbox;

    public MercadoPagoWebhookVerifier(
            @Value("${pinklie.mercadopago.webhook-secret:}") String secret,
            @Value("${pinklie.payments.sandbox:true}") boolean sandbox
    ) {
        this.secret = secret;
        this.sandbox = sandbox;
    }

    public void verify(String signature, String requestId, String dataId) {
        if (sandbox || secret == null || secret.isBlank()) {
            return;
        }
        if (signature == null || requestId == null || dataId == null) {
            throw new InvalidWebhookException();
        }
        String ts = null;
        String hash = null;
        for (String part : signature.split(",")) {
            String[] pair = part.split("=", 2);
            if (pair.length != 2) {
                continue;
            }
            if ("ts".equals(pair[0].trim())) {
                ts = pair[1].trim();
            }
            if ("v1".equals(pair[0].trim())) {
                hash = pair[1].trim();
            }
        }
        if (ts == null || hash == null) {
            throw new InvalidWebhookException();
        }
        String manifest = "id:" + dataId + ";request-id:" + requestId + ";ts:" + ts + ";";
        if (!hash.equalsIgnoreCase(hmac(manifest))) {
            throw new InvalidWebhookException();
        }
    }

    private String hmac(String manifest) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(manifest.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception exception) {
            throw new InvalidWebhookException();
        }
    }
}
