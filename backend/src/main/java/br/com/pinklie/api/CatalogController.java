package br.com.pinklie.api;

import br.com.pinklie.application.dto.CatalogFilterOptionsResponse;
import br.com.pinklie.application.dto.CatalogResponse;
import br.com.pinklie.application.dto.ProductDetailResponse;
import br.com.pinklie.application.usecase.GetProductDetailUseCase;
import br.com.pinklie.application.usecase.ListCatalogFiltersUseCase;
import br.com.pinklie.application.usecase.SearchCatalogUseCase;
import br.com.pinklie.domain.model.CatalogSearchCriteria;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/catalog")
public class CatalogController {

    private final SearchCatalogUseCase searchCatalogUseCase;
    private final GetProductDetailUseCase getProductDetailUseCase;
    private final ListCatalogFiltersUseCase listCatalogFiltersUseCase;

    public CatalogController(
            SearchCatalogUseCase searchCatalogUseCase,
            GetProductDetailUseCase getProductDetailUseCase,
            ListCatalogFiltersUseCase listCatalogFiltersUseCase
    ) {
        this.searchCatalogUseCase = searchCatalogUseCase;
        this.getProductDetailUseCase = getProductDetailUseCase;
        this.listCatalogFiltersUseCase = listCatalogFiltersUseCase;
    }

    @GetMapping("/products")
    public CatalogResponse listProducts(
            @RequestParam(required = false) String q,
            @RequestParam(name = "categoria", required = false) String categoria,
            @RequestParam(name = "tamanho", required = false) String tamanho,
            @RequestParam(name = "cor", required = false) String cor,
            @RequestParam(name = "precoMin", required = false) BigDecimal precoMin,
            @RequestParam(name = "precoMax", required = false) BigDecimal precoMax
    ) {
        return searchCatalogUseCase.execute(new CatalogSearchCriteria(
                q,
                categoria,
                tamanho,
                cor,
                precoMin,
                precoMax
        ));
    }

    @GetMapping("/products/{slug}")
    public ResponseEntity<ProductDetailResponse> getProduct(@PathVariable String slug) {
        return getProductDetailUseCase.execute(slug)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/filters")
    public CatalogFilterOptionsResponse filters() {
        return listCatalogFiltersUseCase.execute();
    }
}
