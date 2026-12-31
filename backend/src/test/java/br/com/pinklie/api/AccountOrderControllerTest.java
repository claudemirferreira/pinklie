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
class AccountOrderControllerTest {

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
    void listWithoutLoginIsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/account/orders"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void emptyListIsOk() throws Exception {
        String token = register();
        mockMvc.perform(get("/api/account/orders")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void customerSeesOwnSiteAndWhatsAppOrders() throws Exception {
        String token = register();
        String siteOrder = checkout(token);
        restoreStock();
        String whatsappOrder = whatsapp(token);

        mockMvc.perform(get("/api/account/orders")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].orderNumber").isNotEmpty())
                .andExpect(jsonPath("$[0].status").isNotEmpty())
                .andExpect(jsonPath("$[0].total").exists())
                .andExpect(jsonPath("$[1].orderNumber").isNotEmpty())
                .andExpect(jsonPath("$[1].status").isNotEmpty())
                .andExpect(jsonPath("$[1].total").exists());

        mockMvc.perform(get("/api/account/orders/" + siteOrder)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderNumber").value(siteOrder))
                .andExpect(jsonPath("$.status").value("AWAITING_PAYMENT"))
                .andExpect(jsonPath("$.channel").value("SITE"))
                .andExpect(jsonPath("$.total").value(553.50))
                .andExpect(jsonPath("$.street").value("Rua das Flores"))
                .andExpect(jsonPath("$.city").value("Manaus"))
                .andExpect(jsonPath("$.items", hasSize(2)))
                .andExpect(jsonPath("$.items[0].productName").isNotEmpty());

        mockMvc.perform(get("/api/account/orders/" + whatsappOrder)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("WHATSAPP_PENDING"))
                .andExpect(jsonPath("$.channel").value("WHATSAPP"))
                .andExpect(jsonPath("$.items", hasSize(2)));
    }

    @Test
    void otherCustomerOrderReturnsNotFound() throws Exception {
        String owner = register();
        String orderNumber = checkout(owner);
        String other = register();

        mockMvc.perform(get("/api/account/orders/" + orderNumber)
                        .header("Authorization", "Bearer " + other))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/account/orders")
                        .header("Authorization", "Bearer " + other))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void anonymousWhatsAppOrderDoesNotAppear() throws Exception {
        String cartToken = "anon-" + UUID.randomUUID();
        addMinimumCart(null, cartToken);
        MvcResult created = mockMvc.perform(post("/api/orders/whatsapp")
                        .header("X-Cart-Token", cartToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerName":"Maria Silva","whatsapp":"92999999999"}
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        String orderNumber = com.jayway.jsonpath.JsonPath.read(created.getResponse().getContentAsString(), "$.orderNumber");
        String token = register();

        mockMvc.perform(get("/api/account/orders")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(get("/api/account/orders/" + orderNumber)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    private String checkout(String token) throws Exception {
        String cartToken = "account-" + UUID.randomUUID();
        addMinimumCart(token, cartToken);
        String addressId = saveManausAddress(token);
        MvcResult result = mockMvc.perform(post("/api/checkout")
                        .header("X-Cart-Token", cartToken)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"addressId":"%s"}
                                """.formatted(addressId)))
                .andExpect(status().isCreated())
                .andReturn();
        return com.jayway.jsonpath.JsonPath.read(result.getResponse().getContentAsString(), "$.orderNumber");
    }

    private String whatsapp(String token) throws Exception {
        String cartToken = "wa-" + UUID.randomUUID();
        addMinimumCart(token, cartToken);
        MvcResult result = mockMvc.perform(post("/api/orders/whatsapp")
                        .header("X-Cart-Token", cartToken)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isCreated())
                .andReturn();
        return com.jayway.jsonpath.JsonPath.read(result.getResponse().getContentAsString(), "$.orderNumber");
    }

    private void addMinimumCart(String token, String cartToken) throws Exception {
        var dress = post("/api/cart/items")
                .header("X-Cart-Token", cartToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"variantId":"%s","quantity":8}
                        """.formatted(DRESS_M));
        var blouse = post("/api/cart/items")
                .header("X-Cart-Token", cartToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"variantId":"%s","quantity":7}
                        """.formatted(BLOUSE_P));
        if (token != null) {
            dress.header("Authorization", "Bearer " + token);
            blouse.header("Authorization", "Bearer " + token);
        }
        mockMvc.perform(dress).andExpect(status().isOk());
        mockMvc.perform(blouse)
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
                                  "name":"Ana Pedidos",
                                  "email":"account-%s@email.com",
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
