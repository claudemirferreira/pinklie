package br.com.pinklie.api;

import br.com.pinklie.application.usecase.MergeCartUseCase;
import br.com.pinklie.domain.policy.MinOrderPolicy;
import br.com.pinklie.domain.repository.CartRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CartControllerTest {

    private static final String VARIANT_STOCK_5 = "cccccccc-cccc-cccc-cccc-cccccccccc07";
    private static final String VARIANT_DRESS_M = "cccccccc-cccc-cccc-cccc-cccccccccc01";
    private static final String VARIANT_BLOUSE_P = "cccccccc-cccc-cccc-cccc-cccccccccc04";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MergeCartUseCase mergeCartUseCase;

    @Autowired
    private CartRepository cartRepository;

    @Test
    void addVariantShowsQuantityAndSubtotal() throws Exception {
        String token = "cart-add-" + UUID.randomUUID();
        mockMvc.perform(post("/api/cart/items")
                        .header("X-Cart-Token", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"variantId":"%s","quantity":2}
                                """.formatted(VARIANT_STOCK_5)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].quantity").value(2))
                .andExpect(jsonPath("$.subtotal").value(139.80));
    }

    @Test
    void anonymousCartPersistsAcrossReload() throws Exception {
        String token = "cart-persist-" + UUID.randomUUID();
        mockMvc.perform(post("/api/cart/items")
                        .header("X-Cart-Token", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"variantId":"%s","quantity":1}
                                """.formatted(VARIANT_DRESS_M)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/cart").header("X-Cart-Token", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].quantity").value(1));
    }

    @Test
    void insufficientStockKeepsPreviousQuantity() throws Exception {
        String token = "cart-stock-" + UUID.randomUUID();
        MvcResult created = mockMvc.perform(post("/api/cart/items")
                        .header("X-Cart-Token", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"variantId":"%s","quantity":2}
                                """.formatted(VARIANT_STOCK_5)))
                .andExpect(status().isOk())
                .andReturn();
        String itemId = com.jayway.jsonpath.JsonPath.read(created.getResponse().getContentAsString(), "$.items[0].id");

        mockMvc.perform(patch("/api/cart/items/" + itemId)
                        .header("X-Cart-Token", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\":9}"))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/cart").header("X-Cart-Token", token))
                .andExpect(jsonPath("$.items[0].quantity").value(2));
    }

    @Test
    void quantityZeroRemovesItem() throws Exception {
        String token = "cart-zero-" + UUID.randomUUID();
        MvcResult created = mockMvc.perform(post("/api/cart/items")
                        .header("X-Cart-Token", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"variantId":"%s","quantity":1}
                                """.formatted(VARIANT_DRESS_M)))
                .andReturn();
        String itemId = com.jayway.jsonpath.JsonPath.read(created.getResponse().getContentAsString(), "$.items[0].id");

        mockMvc.perform(patch("/api/cart/items/" + itemId)
                        .header("X-Cart-Token", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\":0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(0)));
    }

    @Test
    void deleteRemovesItem() throws Exception {
        String token = "cart-delete-" + UUID.randomUUID();
        MvcResult created = mockMvc.perform(post("/api/cart/items")
                        .header("X-Cart-Token", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"variantId":"%s","quantity":1}
                                """.formatted(VARIANT_DRESS_M)))
                .andReturn();
        String itemId = com.jayway.jsonpath.JsonPath.read(created.getResponse().getContentAsString(), "$.items[0].id");

        mockMvc.perform(delete("/api/cart/items/" + itemId).header("X-Cart-Token", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(0)));
    }

    @Test
    void mergeUnitesAnonymousAndUserCartsRespectingStock() throws Exception {
        String token = "cart-merge-" + UUID.randomUUID();
        MvcResult registered = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name":"Merge User",
                                  "email":"merge-%s@email.com",
                                  "password":"senha-forte",
                                  "whatsapp":"92999999999",
                                  "documentType":"CPF",
                                  "document":"%s"
                                }
                                """.formatted(UUID.randomUUID(), uniqueCpf())))
                .andExpect(status().isCreated())
                .andReturn();
        UUID userId = UUID.fromString(com.jayway.jsonpath.JsonPath.read(
                registered.getResponse().getContentAsString(), "$.user.id"));
        var anonymous = cartRepository.getOrCreateAnonymous(token);
        cartRepository.saveItem(anonymous.id(), UUID.fromString(VARIANT_STOCK_5), 3);
        var userCart = cartRepository.getOrCreateForUser(userId);
        cartRepository.saveItem(userCart.id(), UUID.fromString(VARIANT_STOCK_5), 3);

        var merged = mergeCartUseCase.execute(userId, token);

        assertThat(merged.items()).hasSize(1);
        assertThat(merged.items().getFirst().quantity()).isEqualTo(5);
        assertThat(cartRepository.getOrCreateAnonymous(token).items()).isEmpty();
    }

    @Test
    void cartBelowMinimumShowsMissingAmountAndBlocksCheckout() throws Exception {
        String token = "cart-min-" + UUID.randomUUID();
        mockMvc.perform(post("/api/cart/items")
                        .header("X-Cart-Token", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"variantId":"%s","quantity":2}
                                """.formatted(VARIANT_STOCK_5)))
                .andExpect(jsonPath("$.subtotal").value(139.80))
                .andExpect(jsonPath("$.minOrder").value(500.00))
                .andExpect(jsonPath("$.missingToMinOrder").value(360.20))
                .andExpect(jsonPath("$.minOrderReached").value(false));

        mockMvc.perform(post("/api/checkout").header("X-Cart-Token", token))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/orders/whatsapp").header("X-Cart-Token", token))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void cartAtMinimumAllowsCheckoutToContinue() throws Exception {
        String token = "cart-ok-" + UUID.randomUUID();
        mockMvc.perform(post("/api/cart/items")
                        .header("X-Cart-Token", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"variantId":"%s","quantity":8}
                                """.formatted(VARIANT_DRESS_M)))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/cart/items")
                        .header("X-Cart-Token", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"variantId":"%s","quantity":7}
                                """.formatted(VARIANT_BLOUSE_P)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.subtotal").value(528.50))
                .andExpect(jsonPath("$.minOrderReached").value(true))
                .andExpect(jsonPath("$.missingToMinOrder").value(0.00));

        mockMvc.perform(post("/api/checkout").header("X-Cart-Token", token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shippingDoesNotCountTowardMinimum() {
        var result = new MinOrderPolicy().evaluate(new BigDecimal("480.00"), 50000);
        assertThat(result.minOrderReached()).isFalse();
        assertThat(result.missingToMinOrder()).isEqualByComparingTo("20.00");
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
