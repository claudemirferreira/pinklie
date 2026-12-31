package br.com.pinklie.api;

import br.com.pinklie.application.usecase.ExpireUnpaidOrdersUseCase;
import br.com.pinklie.infrastructure.payment.SandboxPaymentGateway;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PaymentControllerTest {

    private static final String DRESS_M = "cccccccc-cccc-cccc-cccc-cccccccccc01";
    private static final String BLOUSE_P = "cccccccc-cccc-cccc-cccc-cccccccccc04";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private SandboxPaymentGateway sandboxPaymentGateway;

    @Autowired
    private ExpireUnpaidOrdersUseCase expireUnpaidOrdersUseCase;

    @AfterEach
    void restore() {
        jdbcTemplate.update("UPDATE product_variants SET stock = 8 WHERE id = ?", UUID.fromString(DRESS_M));
        jdbcTemplate.update("UPDATE product_variants SET stock = 12 WHERE id = ?", UUID.fromString(BLOUSE_P));
        jdbcTemplate.update("UPDATE store_settings SET boleto_enabled = TRUE");
    }

    @Test
    void pixWebhookApprovesOrderAndRepeatedWebhookKeepsPaid() throws Exception {
        String token = register();
        String orderNumber = placeOrder(token);
        MvcResult created = mockMvc.perform(post("/api/payments")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"orderNumber":"%s","method":"PIX"}
                                """.formatted(orderNumber)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.qrCode").isNotEmpty())
                .andReturn();
        String externalId = jdbcTemplate.queryForObject(
                "SELECT external_id FROM payments WHERE id = ?",
                String.class,
                UUID.fromString(com.jayway.jsonpath.JsonPath.read(created.getResponse().getContentAsString(), "$.paymentId"))
        );
        sandboxPaymentGateway.approve(externalId);

        mockMvc.perform(post("/api/webhooks/mercadopago")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type":"payment","data":{"id":"%s"}}
                                """.formatted(externalId)))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/webhooks/mercadopago")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type":"payment","data":{"id":"%s"}}
                                """.formatted(externalId)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/orders/" + orderNumber).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PAID"));
    }

    @Test
    void cardPaymentDoesNotStoreSensitiveData() throws Exception {
        String token = register();
        String orderNumber = placeOrder(token);
        mockMvc.perform(post("/api/payments")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNumber":"%s",
                                  "method":"CARD",
                                  "cardToken":"tok_sandbox_approved",
                                  "paymentMethodId":"visa",
                                  "cardNumber":"4111111111111111",
                                  "cvv":"123"
                                }
                                """.formatted(orderNumber)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.orderStatus").value("PAID"));

        String payload = jdbcTemplate.queryForObject(
                "SELECT payload FROM payments WHERE order_id = (SELECT id FROM orders WHERE order_number = ?)",
                String.class,
                orderNumber
        );
        assertThat(payload).doesNotContain("4111111111111111");
        assertThat(payload).doesNotContain("123");
        Integer columns = jdbcTemplate.queryForObject(
                """
                        SELECT COUNT(*) FROM information_schema.columns
                        WHERE table_name = 'payments' AND column_name IN ('card_number', 'cvv', 'pan')
                        """,
                Integer.class
        );
        assertThat(columns).isZero();
    }

    @Test
    void rejectedCardKeepsOrderAwaitingPayment() throws Exception {
        String token = register();
        String orderNumber = placeOrder(token);
        mockMvc.perform(post("/api/payments")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"orderNumber":"%s","method":"CARD","cardToken":"tok_rejected","paymentMethodId":"visa"}
                                """.formatted(orderNumber)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("REJECTED"))
                .andExpect(jsonPath("$.orderStatus").value("AWAITING_PAYMENT"));
    }

    @Test
    void disabledBoletoReturnsUnprocessable() throws Exception {
        jdbcTemplate.update("UPDATE store_settings SET boleto_enabled = FALSE");
        String token = register();
        String orderNumber = placeOrder(token);
        mockMvc.perform(post("/api/payments")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"orderNumber":"%s","method":"BOLETO"}
                                """.formatted(orderNumber)))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void expiredPixCancelsOrderAndRestoresStock() throws Exception {
        String token = register();
        String orderNumber = placeOrder(token);
        mockMvc.perform(post("/api/payments")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"orderNumber":"%s","method":"PIX"}
                                """.formatted(orderNumber)))
                .andExpect(status().isCreated());

        jdbcTemplate.update(
                "UPDATE payments SET expires_at = NOW() - INTERVAL '1 minute' WHERE order_id = (SELECT id FROM orders WHERE order_number = ?)",
                orderNumber
        );
        expireUnpaidOrdersUseCase.execute();

        mockMvc.perform(get("/api/orders/" + orderNumber).header("Authorization", "Bearer " + token))
                .andExpect(jsonPath("$.status").value("CANCELLED"));
        Integer dressStock = jdbcTemplate.queryForObject(
                "SELECT stock FROM product_variants WHERE id = ?",
                Integer.class,
                UUID.fromString(DRESS_M)
        );
        assertThat(dressStock).isEqualTo(8);
    }

    @Test
    void boletoReturnsDigitableLine() throws Exception {
        String token = register();
        String orderNumber = placeOrder(token);
        mockMvc.perform(post("/api/payments")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"orderNumber":"%s","method":"BOLETO"}
                                """.formatted(orderNumber)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.digitableLine").isNotEmpty())
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    private String placeOrder(String token) throws Exception {
        String cartToken = "pay-" + UUID.randomUUID();
        mockMvc.perform(post("/api/cart/items")
                        .header("X-Cart-Token", cartToken)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"variantId":"%s","quantity":8}
                                """.formatted(DRESS_M)))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/cart/items")
                        .header("X-Cart-Token", cartToken)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"variantId":"%s","quantity":7}
                                """.formatted(BLOUSE_P)))
                .andExpect(status().isOk());
        MvcResult address = mockMvc.perform(post("/api/addresses")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "cep":"69000-000",
                                  "street":"Rua das Flores",
                                  "number":"100",
                                  "neighborhood":"Centro",
                                  "city":"Manaus",
                                  "state":"AM"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        String addressId = com.jayway.jsonpath.JsonPath.read(address.getResponse().getContentAsString(), "$.id");
        MvcResult checkout = mockMvc.perform(post("/api/checkout")
                        .header("X-Cart-Token", cartToken)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"addressId":"%s"}
                                """.formatted(addressId)))
                .andExpect(status().isCreated())
                .andReturn();
        return com.jayway.jsonpath.JsonPath.read(checkout.getResponse().getContentAsString(), "$.orderNumber");
    }

    private String register() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name":"Maria Silva",
                                  "email":"pay-%s@email.com",
                                  "password":"senha-forte",
                                  "whatsapp":"92999999999",
                                  "documentType":"CPF",
                                  "document":"%s"
                                }
                                """.formatted(UUID.randomUUID(), uniqueCpf())))
                .andExpect(status().isCreated())
                .andReturn();
        return com.jayway.jsonpath.JsonPath.read(result.getResponse().getContentAsString(), "$.token");
    }

    private String uniqueCpf() {
        String base = String.format("%09d", ThreadLocalRandom.current().nextInt(1, 1_000_000_000));
        if (base.chars().distinct().count() == 1) {
            base = "123456789";
        }
        int first = cpfDigit(base, 9);
        int second = cpfDigit(base + first, 10);
        return base + first + second;
    }

    private int cpfDigit(String digits, int length) {
        int sum = 0;
        for (int i = 0; i < length; i++) {
            sum += (digits.charAt(i) - '0') * (length + 1 - i);
        }
        int mod = sum % 11;
        return mod < 2 ? 0 : 11 - mod;
    }
}
