package br.com.pinklie.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CatalogControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void anonymousVisitorSeesWholesalePrice() throws Exception {
        mockMvc.perform(get("/api/catalog/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[?(@.code=='PK-1001')].wholesalePrice").value(hasItem(39.90)))
                .andExpect(jsonPath("$.items[?(@.code=='PK-1005')]").isEmpty());
    }

    @Test
    void productWithoutStockIsUnavailable() throws Exception {
        mockMvc.perform(get("/api/catalog/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[?(@.code=='PK-1004')].available").value(hasItem(false)));
    }

    @Test
    void searchByCodeFindsProduct() throws Exception {
        mockMvc.perform(get("/api/catalog/products").param("q", "PK-1001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].code").value("PK-1001"));
    }

    @Test
    void combinedFiltersKeepOnlyMatchingInStockProducts() throws Exception {
        mockMvc.perform(get("/api/catalog/products")
                        .param("categoria", "vestidos")
                        .param("cor", "Azul")
                        .param("tamanho", "M"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].code").value("PK-1001"));
    }

    @Test
    void unknownFilterCombinationReturnsEmptyList() throws Exception {
        mockMvc.perform(get("/api/catalog/products")
                        .param("categoria", "vestidos")
                        .param("cor", "Amarelo")
                        .param("tamanho", "GG"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(0)));
    }

    @Test
    void productDetailShowsGradeAndStock() throws Exception {
        mockMvc.perform(get("/api/catalog/products/vestido-midi-floral"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.wholesalePrice").value(39.90))
                .andExpect(jsonPath("$.variants[?(@.color=='Azul' && @.size=='M')].stock").value(hasItem(8)))
                .andExpect(jsonPath("$.variants[?(@.color=='Rosa' && @.size=='M')].available").value(hasItem(false)));
    }

    @Test
    void inactiveProductReturnsNotFound() throws Exception {
        mockMvc.perform(get("/api/catalog/products/vestido-curto-inativo"))
                .andExpect(status().isNotFound());
    }
}
