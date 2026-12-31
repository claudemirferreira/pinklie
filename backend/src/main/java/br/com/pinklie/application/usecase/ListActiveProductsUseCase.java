package br.com.pinklie.application.usecase;

import br.com.pinklie.application.dto.CatalogResponse;
import br.com.pinklie.domain.model.CatalogSearchCriteria;

public class ListActiveProductsUseCase {

    private final SearchCatalogUseCase searchCatalogUseCase;

    public ListActiveProductsUseCase(SearchCatalogUseCase searchCatalogUseCase) {
        this.searchCatalogUseCase = searchCatalogUseCase;
    }

    public CatalogResponse execute() {
        return searchCatalogUseCase.execute(CatalogSearchCriteria.empty());
    }
}
