package br.com.pinklie.api;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AdminPanelControllerTest {

    private static final String DRESS_M = "cccccccc-cccc-cccc-cccc-cccccccccc01";
    private static final String BLOUSE_P = "cccccccc-cccc-cccc-cccc-cccccccccc04";
    private static final String DRESSES = "11111111-1111-1111-1111-111111111111";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @AfterEach
    void restore() {
        jdbcTemplate.update("UPDATE product_variants SET stock = 8 WHERE id = ?", UUID.fromString(DRESS_M));
        jdbcTemplate.update("UPDATE product_variants SET stock = 12 WHERE id = ?", UUID.fromString(BLOUSE_P));
        jdbcTemplate.update("UPDATE products SET active = FALSE WHERE code LIKE 'PK-ADM-%'");
        jdbcTemplate.update("""
                UPDATE store_settings
                SET min_order_cents = 50000,
                    manaus_shipping_cents = 2500,
                    manaus_deadline_days = 2,
                    whatsapp_number = '5592999999999',
                    pix_enabled = TRUE,
                    card_enabled = TRUE,
                    boleto_enabled = TRUE
                """);
    }

    @Test
    void adminPublishesProductVisibleInCatalog() throws Exception {
        String admin = loginAdmin();
        String code = "PK-ADM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        MvcResult created = mockMvc.perform(post("/api/admin/products")
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productJson(code, "Saia admin teste " + code, "49.90", true)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value(code))
                .andExpect(jsonPath("$.wholesalePrice").value(49.90))
                .andReturn();
        String id = com.jayway.jsonpath.JsonPath.read(created.getResponse().getContentAsString(), "$.id");
        mockMvc.perform(multipart("/api/admin/products/" + id + "/images")
                        .file(new MockMultipartFile("file", "foto.png", "image/png", new byte[] {1, 2, 3, 4}))
                        .header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.images", hasSize(1)));

        mockMvc.perform(get("/api/catalog/products").param("q", code))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].wholesalePrice").value(49.90));
    }

    @Test
    void inactivatingProductHidesItFromStore() throws Exception {
        String admin = loginAdmin();
        String code = "PK-ADM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        MvcResult created = mockMvc.perform(post("/api/admin/products")
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productJson(code, "Blusa inativar " + code, "39.90", true)))
                .andExpect(status().isCreated())
                .andReturn();
        String id = com.jayway.jsonpath.JsonPath.read(created.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(patch("/api/admin/products/" + id + "/activation")
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"active":false}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));

        mockMvc.perform(get("/api/catalog/products").param("q", code))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(0)));
    }

    @Test
    void duplicateProductCodeReturnsConflict() throws Exception {
        String admin = loginAdmin();
        mockMvc.perform(post("/api/admin/products")
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productJson("PK-1001", "Copia vestido", "39.90", true)))
                .andExpect(status().isConflict());
    }

    @Test
    void customerCannotManageProducts() throws Exception {
        String customer = register();
        mockMvc.perform(get("/api/admin/products").header("Authorization", "Bearer " + customer))
                .andExpect(status().isForbidden());
    }

    @Test
    void changingMinimumAppliesToNextCart() throws Exception {
        String admin = loginAdmin();
        mockMvc.perform(put("/api/admin/settings")
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(settingsJson("600.00", true, true, true)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.minOrder").value(600.00));

        String cartToken = "min-" + UUID.randomUUID();
        mockMvc.perform(post("/api/cart/items")
                        .header("X-Cart-Token", cartToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"variantId":"%s","quantity":8}
                                """.formatted(DRESS_M)))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/cart/items")
                        .header("X-Cart-Token", cartToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"variantId":"%s","quantity":7}
                                """.formatted(BLOUSE_P)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.minOrder").value(600.00))
                .andExpect(jsonPath("$.minOrderReached").value(false));
    }

    @Test
    void disablingBoletoHidesItFromCheckout() throws Exception {
        String admin = loginAdmin();
        mockMvc.perform(put("/api/admin/settings")
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(settingsJson("500.00", true, true, false)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.boletoEnabled").value(false));

        String token = register();
        String orderNumber = checkout(token);
        mockMvc.perform(get("/api/orders/" + orderNumber).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.boletoEnabled").value(false));
    }

    @Test
    void disablingAllPaymentsIsRejected() throws Exception {
        String admin = loginAdmin();
        mockMvc.perform(put("/api/admin/settings")
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(settingsJson("500.00", false, false, false)))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void zeroMinimumIsRejected() throws Exception {
        String admin = loginAdmin();
        mockMvc.perform(put("/api/admin/settings")
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(settingsJson("0.00", true, true, true)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void adminQueueShowsSiteAndWhatsAppOrders() throws Exception {
        String admin = loginAdmin();
        String customer = register();
        String siteOrder = checkout(customer);
        restoreStock();
        String whatsappOrder = whatsapp();

        mockMvc.perform(get("/api/admin/orders").header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.orderNumber=='" + siteOrder + "')].channel").value(hasItem("SITE")))
                .andExpect(jsonPath("$[?(@.orderNumber=='" + whatsappOrder + "')].channel").value(hasItem("WHATSAPP")));
    }

    @Test
    void adminMarksOutForDeliveryAsDelivered() throws Exception {
        String admin = loginAdmin();
        String customer = register();
        String orderNumber = checkout(customer);
        String orderId = orderId(orderNumber);
        markPaid(admin, orderId);
        changeStatus(admin, orderId, "SEPARATING");
        changeStatus(admin, orderId, "OUT_FOR_DELIVERY");

        mockMvc.perform(patch("/api/admin/orders/" + orderId + "/status")
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"DELIVERED"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DELIVERED"));
    }

    @Test
    void cancellingPaidOrderRestoresStock() throws Exception {
        String admin = loginAdmin();
        String customer = register();
        String orderNumber = checkout(customer);
        String orderId = orderId(orderNumber);
        markPaid(admin, orderId);

        mockMvc.perform(patch("/api/admin/orders/" + orderId + "/status")
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"CANCELLED"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        Integer dressStock = jdbcTemplate.queryForObject(
                "SELECT stock FROM product_variants WHERE id = ?",
                Integer.class,
                UUID.fromString(DRESS_M)
        );
        org.assertj.core.api.Assertions.assertThat(dressStock).isEqualTo(8);
    }

    @Test
    void adminFindsCustomerByCpfAndSeesHistory() throws Exception {
        String admin = loginAdmin();
        String email = "cli-admin-" + UUID.randomUUID() + "@email.com";
        String cpf = uniqueCpf();
        MvcResult registered = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name":"Revendedora Busca",
                                  "email":"%s",
                                  "password":"senha-forte",
                                  "whatsapp":"92977776666",
                                  "documentType":"CPF",
                                  "document":"%s"
                                }
                                """.formatted(email, cpf)))
                .andExpect(status().isCreated())
                .andReturn();
        String token = com.jayway.jsonpath.JsonPath.read(registered.getResponse().getContentAsString(), "$.token");
        String userId = com.jayway.jsonpath.JsonPath.read(registered.getResponse().getContentAsString(), "$.user.id");
        String orderNumber = checkout(token);

        mockMvc.perform(get("/api/admin/customers").param("q", cpf).header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].document").value(cpf))
                .andExpect(jsonPath("$[0].name").value("Revendedora Busca"));

        mockMvc.perform(get("/api/admin/customers/" + userId).header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orders[0].orderNumber").value(orderNumber));
    }

    @Test
    void customerCannotSearchCustomers() throws Exception {
        String customer = register();
        mockMvc.perform(get("/api/admin/customers").header("Authorization", "Bearer " + customer))
                .andExpect(status().isForbidden());
    }

    @Test
    void missingCustomerReturnsNotFound() throws Exception {
        String admin = loginAdmin();
        mockMvc.perform(get("/api/admin/customers/" + UUID.randomUUID()).header("Authorization", "Bearer " + admin))
                .andExpect(status().isNotFound());
    }

    private void markPaid(String admin, String orderId) throws Exception {
        changeStatus(admin, orderId, "PAID");
    }

    private void changeStatus(String admin, String orderId, String status) throws Exception {
        mockMvc.perform(patch("/api/admin/orders/" + orderId + "/status")
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"%s"}
                                """.formatted(status)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(status));
    }

    private String checkout(String token) throws Exception {
        String cartToken = "admin-panel-" + UUID.randomUUID();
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

    private String whatsapp() throws Exception {
        String cartToken = "admin-wa-" + UUID.randomUUID();
        addMinimumCart(null, cartToken);
        MvcResult created = mockMvc.perform(post("/api/orders/whatsapp")
                        .header("X-Cart-Token", cartToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerName":"Maria Silva","whatsapp":"92999999999"}
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        return com.jayway.jsonpath.JsonPath.read(created.getResponse().getContentAsString(), "$.orderNumber");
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
        mockMvc.perform(blouse).andExpect(status().isOk());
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

    private String orderId(String orderNumber) {
        return jdbcTemplate.queryForObject("SELECT id FROM orders WHERE order_number = ?", UUID.class, orderNumber).toString();
    }

    private void restoreStock() {
        jdbcTemplate.update("UPDATE product_variants SET stock = 8 WHERE id = ?", UUID.fromString(DRESS_M));
        jdbcTemplate.update("UPDATE product_variants SET stock = 12 WHERE id = ?", UUID.fromString(BLOUSE_P));
    }

    private String productJson(String code, String name, String price, boolean active) {
        return """
                {
                  "categoryId":"%s",
                  "name":"%s",
                  "code":"%s",
                  "description":"Peça de teste do painel",
                  "wholesalePrice":%s,
                  "active":%s,
                  "variants":[{"color":"Verde","size":"M","stock":5}]
                }
                """.formatted(DRESSES, name, code, price, active);
    }

    private String settingsJson(String minOrder, boolean pix, boolean card, boolean boleto) {
        return """
                {
                  "minOrder":%s,
                  "manausShipping":25.00,
                  "manausDeadlineDays":2,
                  "whatsappNumber":"5592999999999",
                  "pixEnabled":%s,
                  "cardEnabled":%s,
                  "boletoEnabled":%s
                }
                """.formatted(minOrder, pix, card, boleto);
    }

    private String loginAdmin() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"nina.v@example.com","password":"senha-forte"}
                                """))
                .andExpect(status().isOk())
                .andReturn();
        return com.jayway.jsonpath.JsonPath.read(result.getResponse().getContentAsString(), "$.token");
    }

    private String register() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name":"Cliente Admin",
                                  "email":"admin-panel-%s@email.com",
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
