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

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class WhatsAppOrderControllerTest {

    private static final String DRESS_M = "cccccccc-cccc-cccc-cccc-cccccccccc01";
    private static final String BLOUSE_P = "cccccccc-cccc-cccc-cccc-cccccccccc04";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @AfterEach
    void restore() {
        jdbcTemplate.update("UPDATE product_variants SET stock = 8 WHERE id = ?", UUID.fromString(DRESS_M));
        jdbcTemplate.update("UPDATE product_variants SET stock = 12 WHERE id = ?", UUID.fromString(BLOUSE_P));
        jdbcTemplate.update("UPDATE store_settings SET whatsapp_number = '5592999999999'");
    }

    @Test
    void storeContactReturnsConfiguredWhatsApp() throws Exception {
        mockMvc.perform(get("/api/store/contact"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.whatsappNumber").value("5592999999999"));
    }

    @Test
    void whatsappOrderReservesStockAndReturnsReadyMessage() throws Exception {
        String token = fillMinimumCart();
        MvcResult created = mockMvc.perform(post("/api/orders/whatsapp")
                        .header("X-Cart-Token", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerName":"Maria Silva",
                                  "whatsapp":"92999999999",
                                  "address":{
                                    "cep":"69000-000",
                                    "street":"Rua A",
                                    "number":"10",
                                    "district":"Centro",
                                    "city":"Manaus",
                                    "state":"AM"
                                  }
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("WHATSAPP_PENDING"))
                .andExpect(jsonPath("$.whatsappUrl", containsString("https://wa.me/5592999999999")))
                .andExpect(jsonPath("$.whatsappUrl", containsString("Maria")))
                .andReturn();

        String orderNumber = com.jayway.jsonpath.JsonPath.read(created.getResponse().getContentAsString(), "$.orderNumber");
        String status = jdbcTemplate.queryForObject(
                "SELECT status FROM orders WHERE order_number = ?",
                String.class,
                orderNumber
        );
        String channel = jdbcTemplate.queryForObject(
                "SELECT channel FROM orders WHERE order_number = ?",
                String.class,
                orderNumber
        );
        Integer dressStock = jdbcTemplate.queryForObject(
                "SELECT stock FROM product_variants WHERE id = ?",
                Integer.class,
                UUID.fromString(DRESS_M)
        );
        assertThat(status).isEqualTo("WHATSAPP_PENDING");
        assertThat(channel).isEqualTo("WHATSAPP");
        assertThat(dressStock).isZero();
    }

    @Test
    void whatsappOrderBelowMinimumIsRejected() throws Exception {
        String token = "wa-min-" + UUID.randomUUID();
        mockMvc.perform(post("/api/cart/items")
                        .header("X-Cart-Token", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"variantId":"%s","quantity":2}
                                """.formatted(BLOUSE_P)))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/orders/whatsapp")
                        .header("X-Cart-Token", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerName":"Maria Silva","whatsapp":"92999999999"}
                                """))
                .andExpect(status().isUnprocessableEntity());
        Integer orders = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM orders WHERE customer_whatsapp = '92999999999' AND status = 'WHATSAPP_PENDING' AND subtotal_cents = 5980",
                Integer.class
        );
        assertThat(orders).isZero();
    }

    @Test
    void adminConfirmsWhatsAppOrderAsPaid() throws Exception {
        String orderId = createPendingOrder();
        String admin = loginAdmin();
        mockMvc.perform(post("/api/admin/orders/" + orderId + "/confirm")
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"paymentAlreadyReceived":true,"shipping":25.00}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PAID"))
                .andExpect(jsonPath("$.shipping").value(25.00));
    }

    @Test
    void adminCancelsWhatsAppOrderAndRestoresStock() throws Exception {
        String orderId = createPendingOrder();
        String admin = loginAdmin();
        mockMvc.perform(post("/api/admin/orders/" + orderId + "/cancel")
                        .header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
        Integer dressStock = jdbcTemplate.queryForObject(
                "SELECT stock FROM product_variants WHERE id = ?",
                Integer.class,
                UUID.fromString(DRESS_M)
        );
        assertThat(dressStock).isEqualTo(8);
    }

    @Test
    void customerCannotOpenAdminOrder() throws Exception {
        String orderId = createPendingOrder();
        String customer = registerCustomer();
        mockMvc.perform(get("/api/admin/orders/" + orderId)
                        .header("Authorization", "Bearer " + customer))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanAdjustWhatsAppOrder() throws Exception {
        String orderId = createPendingOrder();
        String admin = loginAdmin();
        MvcResult detail = mockMvc.perform(get("/api/admin/orders/" + orderId)
                        .header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk())
                .andReturn();
        String itemId = com.jayway.jsonpath.JsonPath.read(detail.getResponse().getContentAsString(), "$.items[0].id");
        mockMvc.perform(patch("/api/admin/orders/" + orderId)
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"shipping":25.00,"paymentMethod":"PIX","items":[{"id":"%s","quantity":8}]}
                                """.formatted(itemId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paymentMethod").value("PIX"));
    }

    private String createPendingOrder() throws Exception {
        String token = fillMinimumCart();
        MvcResult created = mockMvc.perform(post("/api/orders/whatsapp")
                        .header("X-Cart-Token", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerName":"Maria Silva","whatsapp":"92988887777"}
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        String orderNumber = com.jayway.jsonpath.JsonPath.read(created.getResponse().getContentAsString(), "$.orderNumber");
        return jdbcTemplate.queryForObject("SELECT id FROM orders WHERE order_number = ?", UUID.class, orderNumber).toString();
    }

    private String fillMinimumCart() throws Exception {
        String token = "wa-" + UUID.randomUUID();
        mockMvc.perform(post("/api/cart/items")
                        .header("X-Cart-Token", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"variantId":"%s","quantity":8}
                                """.formatted(DRESS_M)))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/cart/items")
                        .header("X-Cart-Token", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"variantId":"%s","quantity":7}
                                """.formatted(BLOUSE_P)))
                .andExpect(status().isOk());
        return token;
    }

    private String loginAdmin() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"nina.v@example.com","password":"senha-forte"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.role").value("ADMIN"))
                .andReturn();
        return com.jayway.jsonpath.JsonPath.read(result.getResponse().getContentAsString(), "$.token");
    }

    private String registerCustomer() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name":"Cliente Comum",
                                  "email":"cli-%s@email.com",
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
        String base = String.format("%09d", java.util.concurrent.ThreadLocalRandom.current().nextInt(1, 1_000_000_000));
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
