package br.com.pinklie.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void registerWithValidCpfActivatesAccountAndIssuesToken() throws Exception {
        String email = "cpf-" + UUID.randomUUID() + "@email.com";
        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody("Maria Silva", email, "CPF", uniqueCpf())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.user.role").value("CUSTOMER"))
                .andReturn();

        String token = com.jayway.jsonpath.JsonPath.read(result.getResponse().getContentAsString(), "$.token");
        String cartToken = "auth-cart-" + UUID.randomUUID();
        mockMvc.perform(post("/api/cart/items")
                        .header("X-Cart-Token", cartToken)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"variantId":"cccccccc-cccc-cccc-cccc-cccccccccc01","quantity":8}
                                """))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/cart/items")
                        .header("X-Cart-Token", cartToken)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"variantId":"cccccccc-cccc-cccc-cccc-cccccccccc04","quantity":7}
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/checkout")
                        .header("X-Cart-Token", cartToken)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"addressId":"00000000-0000-0000-0000-000000000001"}
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void registerWithValidCnpjActivatesAccountWithoutApproval() throws Exception {
        String email = "cnpj-" + UUID.randomUUID() + "@email.com";
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody("Loja Rosa", email, "CNPJ", uniqueCnpj())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.user.role").value("CUSTOMER"));
    }

    @Test
    void invalidCpfIsRejected() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody("Maria Silva", "invalido-" + UUID.randomUUID() + "@email.com", "CPF", "00000000000")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.document").value("CPF inválido"));
    }

    @Test
    void loginWithInvalidPasswordReturnsUnauthorized() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"ninguem@email.com","password":"errada"}
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void loginMergesAnonymousCartIntoAccount() throws Exception {
        String email = "login-" + UUID.randomUUID() + "@email.com";
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody("Ana Souza", email, "CPF", uniqueCpf())))
                .andExpect(status().isCreated());

        String cartToken = "merge-login-" + UUID.randomUUID();
        mockMvc.perform(post("/api/cart/items")
                        .header("X-Cart-Token", cartToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"variantId":"cccccccc-cccc-cccc-cccc-cccccccccc07","quantity":2}
                                """))
                .andExpect(status().isOk());

        MvcResult login = mockMvc.perform(post("/api/auth/login")
                        .header("X-Cart-Token", cartToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"senha-forte"}
                                """.formatted(email)))
                .andExpect(status().isOk())
                .andReturn();
        String token = com.jayway.jsonpath.JsonPath.read(login.getResponse().getContentAsString(), "$.token");

        mockMvc.perform(get("/api/cart")
                        .header("X-Cart-Token", cartToken)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].quantity").value(2));
    }

    private String registerBody(String name, String email, String type, String document) {
        return """
                {
                  "name":"%s",
                  "email":"%s",
                  "password":"senha-forte",
                  "whatsapp":"92999999999",
                  "documentType":"%s",
                  "document":"%s"
                }
                """.formatted(name, email, type, document);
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

    private String uniqueCnpj() {
        String base = String.format("%012d", ThreadLocalRandom.current().nextLong(1, 1_000_000_000_000L));
        if (base.chars().distinct().count() == 1) {
            base = "112223330001";
        }
        int first = cnpjDigit(base, new int[]{5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2});
        int second = cnpjDigit(base + first, new int[]{6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2});
        return base + first + second;
    }

    private int cnpjDigit(String digits, int[] weights) {
        int sum = 0;
        for (int i = 0; i < weights.length; i++) {
            sum += (digits.charAt(i) - '0') * weights[i];
        }
        int mod = sum % 11;
        return mod < 2 ? 0 : 11 - mod;
    }
}
