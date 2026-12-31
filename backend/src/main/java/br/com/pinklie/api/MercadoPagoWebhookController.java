package br.com.pinklie.api;

import br.com.pinklie.application.usecase.HandlePaymentWebhookUseCase;
import br.com.pinklie.infrastructure.payment.MercadoPagoWebhookVerifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@RestController
public class MercadoPagoWebhookController {

    private final HandlePaymentWebhookUseCase handlePaymentWebhookUseCase;
    private final MercadoPagoWebhookVerifier webhookVerifier;
    private final ObjectMapper objectMapper;

    public MercadoPagoWebhookController(
            HandlePaymentWebhookUseCase handlePaymentWebhookUseCase,
            MercadoPagoWebhookVerifier webhookVerifier,
            ObjectMapper objectMapper
    ) {
        this.handlePaymentWebhookUseCase = handlePaymentWebhookUseCase;
        this.webhookVerifier = webhookVerifier;
        this.objectMapper = objectMapper;
    }

    @PostMapping("/api/webhooks/mercadopago")
    public ResponseEntity<Void> receive(
            @RequestBody(required = false) String body,
            @RequestParam(value = "data.id", required = false) String queryId,
            @RequestHeader(value = "x-signature", required = false) String signature,
            @RequestHeader(value = "x-request-id", required = false) String requestId
    ) throws Exception {
        String dataId = queryId;
        if ((dataId == null || dataId.isBlank()) && body != null && !body.isBlank()) {
            JsonNode json = objectMapper.readTree(body);
            dataId = json.path("data").path("id").asText(null);
        }
        webhookVerifier.verify(signature, requestId, dataId);
        handlePaymentWebhookUseCase.execute(dataId);
        return ResponseEntity.ok().build();
    }
}
