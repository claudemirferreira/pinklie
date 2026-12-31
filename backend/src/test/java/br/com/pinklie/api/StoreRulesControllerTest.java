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

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class StoreRulesControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @AfterEach
    void restore() {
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
    void visitorReadsCurrentStoreRules() throws Exception {
        mockMvc.perform(get("/api/store/rules"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.publicWholesalePrice").value(true))
                .andExpect(jsonPath("$.acceptsCpf").value(true))
                .andExpect(jsonPath("$.acceptsCnpj").value(true))
                .andExpect(jsonPath("$.immediatePurchase").value(true))
                .andExpect(jsonPath("$.minOrder").value(500.00))
                .andExpect(jsonPath("$.deliveryCity").value("Manaus"))
                .andExpect(jsonPath("$.paymentMethods", contains("PIX", "CARD", "BOLETO")))
                .andExpect(jsonPath("$.orderChannels", contains("SITE", "WHATSAPP")));
    }

    @Test
    void updatedMinimumAppearsInStoreRules() throws Exception {
        String admin = loginAdmin();
        mockMvc.perform(put("/api/admin/settings")
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "minOrder":600.00,
                                  "manausShipping":25.00,
                                  "manausDeadlineDays":2,
                                  "whatsappNumber":"5592999999999",
                                  "pixEnabled":true,
                                  "cardEnabled":true,
                                  "boletoEnabled":true
                                }
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/store/rules"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.minOrder").value(600.00));
    }

    @Test
    void disabledPaymentMethodLeavesStoreRules() throws Exception {
        String admin = loginAdmin();
        mockMvc.perform(put("/api/admin/settings")
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "minOrder":500.00,
                                  "manausShipping":25.00,
                                  "manausDeadlineDays":2,
                                  "whatsappNumber":"5592999999999",
                                  "pixEnabled":true,
                                  "cardEnabled":true,
                                  "boletoEnabled":false
                                }
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/store/rules"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paymentMethods", hasItem("PIX")))
                .andExpect(jsonPath("$.paymentMethods", hasItem("CARD")))
                .andExpect(jsonPath("$.paymentMethods", not(hasItem("BOLETO"))));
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
}
