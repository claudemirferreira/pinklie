package br.com.pinklie.application.usecase;

import br.com.pinklie.application.dto.CatalogResponse;
import br.com.pinklie.application.dto.ProductCardResponse;
import br.com.pinklie.domain.model.CatalogSearchCriteria;
import br.com.pinklie.domain.repository.ProductRepository;

public class SearchCatalogUseCase {

    private final ProductRepository productRepository;

    public SearchCatalogUseCase(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public CatalogResponse execute(CatalogSearchCriteria criteria) {
        var items = productRepository.searchActive(criteria).stream()
                .map(product -> new ProductCardResponse(
                        product.id(),
                        product.slug(),
                        product.name(),
                        product.code(),
                        product.wholesalePrice(),
                        product.imageUrl(),
                        product.available()
                ))
                .toList();
        return new CatalogResponse(items);
    }
}
