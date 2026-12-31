package br.com.pinklie.infrastructure.payment;

import br.com.pinklie.application.exception.PaymentGatewayException;
import br.com.pinklie.domain.payment.GatewayCharge;
import br.com.pinklie.domain.payment.GatewayChargeRequest;
import br.com.pinklie.domain.payment.GatewayPayment;
import br.com.pinklie.domain.payment.PaymentGateway;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Component
@ConditionalOnProperty(name = "pinklie.payments.sandbox", havingValue = "false", matchIfMissing = true)
public class MercadoPagoPaymentGateway implements PaymentGateway {

    private final String accessToken;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient = HttpClient.newHttpClient();

    public MercadoPagoPaymentGateway(
            @Value("${pinklie.mercadopago.access-token:}") String accessToken,
            ObjectMapper objectMapper
    ) {
        this.accessToken = accessToken;
        this.objectMapper = objectMapper;
    }

    @Override
    public GatewayCharge create(GatewayChargeRequest request) {
        if (accessToken == null || accessToken.isBlank()) {
            throw new PaymentGatewayException("Mercado Pago não configurado");
        }
        try {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("transaction_amount", request.amount());
            body.put("description", "Pedido " + request.orderNumber());
            body.put("external_reference", request.orderNumber());
            body.put("payment_method_id", paymentMethodId(request));
            if (request.expiresAt() != null) {
                body.put("date_of_expiration", request.expiresAt().toString());
            }
            if ("CARD".equals(request.method())) {
                body.put("token", request.cardToken());
                body.put("installments", request.installments() == null ? 1 : request.installments());
            }
            Map<String, Object> payer = new LinkedHashMap<>();
            payer.put("email", request.payerEmail());
            payer.put("first_name", request.payerName());
            payer.put("identification", Map.of("type", request.documentType(), "number", request.document()));
            payer.put("address", Map.of(
                    "zip_code", request.cep().replace("-", ""),
                    "street_name", request.street(),
                    "street_number", request.number(),
                    "neighborhood", request.neighborhood(),
                    "city", request.city(),
                    "federal_unit", request.state()
            ));
            body.put("payer", payer);

            HttpRequest httpRequest = HttpRequest.newBuilder(URI.create("https://api.mercadopago.com/v1/payments"))
                    .header("Authorization", "Bearer " + accessToken)
                    .header("Content-Type", "application/json")
                    .header("X-Idempotency-Key", UUID.randomUUID().toString())
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body)))
                    .build();
            HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 300) {
                throw new PaymentGatewayException("Não foi possível criar a cobrança");
            }
            JsonNode json = objectMapper.readTree(response.body());
            JsonNode transaction = json.path("point_of_interaction").path("transaction_data");
            String expires = json.path("date_of_expiration").asText(null);
            return new GatewayCharge(
                    json.path("id").asText(),
                    mapStatus(json.path("status").asText()),
                    textOrNull(transaction.path("qr_code")),
                    textOrNull(transaction.path("qr_code_base64")),
                    textOrNull(json.path("transaction_details").path("digitable_line")),
                    expires == null || expires.isBlank() ? request.expiresAt() : OffsetDateTime.parse(expires),
                    sanitize(json)
            );
        } catch (PaymentGatewayException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new PaymentGatewayException("Não foi possível criar a cobrança");
        }
    }

    @Override
    public GatewayPayment fetch(String externalId) {
        if (accessToken == null || accessToken.isBlank()) {
            throw new PaymentGatewayException("Mercado Pago não configurado");
        }
        try {
            HttpRequest httpRequest = HttpRequest.newBuilder(URI.create("https://api.mercadopago.com/v1/payments/" + externalId))
                    .header("Authorization", "Bearer " + accessToken)
                    .GET()
                    .build();
            HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 300) {
                throw new PaymentGatewayException("Não foi possível consultar o pagamento");
            }
            JsonNode json = objectMapper.readTree(response.body());
            return new GatewayPayment(externalId, mapStatus(json.path("status").asText()));
        } catch (PaymentGatewayException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new PaymentGatewayException("Não foi possível consultar o pagamento");
        }
    }

    private String paymentMethodId(GatewayChargeRequest request) {
        return switch (request.method()) {
            case "PIX" -> "pix";
            case "BOLETO" -> "bolbradesco";
            case "CARD" -> request.paymentMethodId();
            default -> throw new PaymentGatewayException("Meio de pagamento inválido");
        };
    }

    private String mapStatus(String status) {
        return switch (status) {
            case "approved" -> "APPROVED";
            case "rejected", "cancelled" -> "REJECTED";
            default -> "PENDING";
        };
    }

    private String textOrNull(JsonNode node) {
        String value = node.asText(null);
        return value == null || value.isBlank() || "null".equals(value) ? null : value;
    }

    private String sanitize(JsonNode json) {
        return "{\"id\":\"" + json.path("id").asText() + "\",\"status\":\"" + json.path("status").asText() + "\"}";
    }
}
