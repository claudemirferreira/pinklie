package br.com.pinklie.application.usecase;

import br.com.pinklie.application.dto.CatalogFilterOptionsResponse;
import br.com.pinklie.application.dto.CategoryResponse;
import br.com.pinklie.domain.repository.CategoryRepository;

public class ListCatalogFiltersUseCase {

    private final CategoryRepository categoryRepository;

    public ListCatalogFiltersUseCase(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public CatalogFilterOptionsResponse execute() {
        var options = categoryRepository.loadFilterOptions();
        return new CatalogFilterOptionsResponse(
                options.categories().stream()
                        .map(category -> new CategoryResponse(category.id(), category.name(), category.slug()))
                        .toList(),
                options.sizes(),
                options.colors()
        );
    }
}
