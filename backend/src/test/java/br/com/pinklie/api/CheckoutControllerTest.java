package br.com.pinklie.api;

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

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CheckoutControllerTest {

    private static final String DRESS_M = "cccccccc-cccc-cccc-cccc-cccccccccc01";
    private static final String BLOUSE_P = "cccccccc-cccc-cccc-cccc-cccccccccc04";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @AfterEach
    void restoreStock() {
        jdbcTemplate.update("UPDATE product_variants SET stock = 8 WHERE id = ?", UUID.fromString(DRESS_M));
        jdbcTemplate.update("UPDATE product_variants SET stock = 12 WHERE id = ?", UUID.fromString(BLOUSE_P));
    }

    @Test
    void manausQuoteReturnsShippingAndDeadline() throws Exception {
        mockMvc.perform(post("/api/shipping/quote")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"cep":"69000-000","city":"Manaus","state":"AM"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eligible").value(true))
                .andExpect(jsonPath("$.city").value("Manaus"))
                .andExpect(jsonPath("$.shipping").value(25.00))
                .andExpect(jsonPath("$.deadlineDays").value(2));
    }

    @Test
    void incompleteCepIsRejected() throws Exception {
        mockMvc.perform(post("/api/shipping/quote")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"cep":"69000","city":"Manaus","state":"AM"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void addressOutsideManausIsBlocked() throws Exception {
        mockMvc.perform(post("/api/shipping/quote")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"cep":"69150-000","city":"Parintins","state":"AM"}
                                """))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("DELIVERY_ONLY_MANAUS"));
    }

    @Test
    void checkoutWithoutLoginIsUnauthorized() throws Exception {
        mockMvc.perform(post("/api/checkout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"addressId":"00000000-0000-0000-0000-000000000001"}
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void validCheckoutCreatesOrderDecreasesStockAndClearsCart() throws Exception {
        String token = register();
        String cartToken = "checkout-" + UUID.randomUUID();
        addMinimumCart(token, cartToken);
        String addressId = saveManausAddress(token);

        mockMvc.perform(post("/api/checkout")
                        .header("X-Cart-Token", cartToken)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"addressId":"%s"}
                                """.formatted(addressId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("AWAITING_PAYMENT"))
                .andExpect(jsonPath("$.subtotal").value(528.50))
                .andExpect(jsonPath("$.shipping").value(25.00))
                .andExpect(jsonPath("$.total").value(553.50))
                .andExpect(jsonPath("$.orderNumber").isNotEmpty());

        mockMvc.perform(get("/api/cart")
                        .header("X-Cart-Token", cartToken)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(0)));

        Integer dressStock = jdbcTemplate.queryForObject(
                "SELECT stock FROM product_variants WHERE id = ?",
                Integer.class,
                UUID.fromString(DRESS_M)
        );
        Integer blouseStock = jdbcTemplate.queryForObject(
                "SELECT stock FROM product_variants WHERE id = ?",
                Integer.class,
                UUID.fromString(BLOUSE_P)
        );
        org.assertj.core.api.Assertions.assertThat(dressStock).isEqualTo(0);
        org.assertj.core.api.Assertions.assertThat(blouseStock).isEqualTo(5);
    }

    @Test
    void checkoutBelowMinimumIsRejected() throws Exception {
        String token = register();
        String cartToken = "checkout-min-" + UUID.randomUUID();
        mockMvc.perform(post("/api/cart/items")
                        .header("X-Cart-Token", cartToken)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"variantId":"%s","quantity":1}
                                """.formatted(DRESS_M)))
                .andExpect(status().isOk());
        String addressId = saveManausAddress(token);

        mockMvc.perform(post("/api/checkout")
                        .header("X-Cart-Token", cartToken)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"addressId":"%s"}
                                """.formatted(addressId)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.missingToMinOrder").exists());
    }

    private void addMinimumCart(String token, String cartToken) throws Exception {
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
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.minOrderReached").value(true));
    }

    private String saveManausAddress(String token) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/addresses")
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
        return com.jayway.jsonpath.JsonPath.read(result.getResponse().getContentAsString(), "$.id");
    }

    private String register() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name":"Maria Silva",
                                  "email":"checkout-%s@email.com",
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
