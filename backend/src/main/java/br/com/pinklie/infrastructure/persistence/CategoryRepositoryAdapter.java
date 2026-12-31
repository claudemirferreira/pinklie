package br.com.pinklie.infrastructure.persistence;

import br.com.pinklie.domain.model.CatalogFilterOptions;
import br.com.pinklie.domain.model.Category;
import br.com.pinklie.domain.repository.CategoryRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class CategoryRepositoryAdapter implements CategoryRepository {

    private final SpringDataCategoryRepository categoryRepository;

    public CategoryRepositoryAdapter(SpringDataCategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public CatalogFilterOptions loadFilterOptions() {
        var categories = categoryRepository.findByActiveTrueOrderByNameAsc().stream()
                .map(category -> new Category(category.getId(), category.getName(), category.getSlug()))
                .toList();
        return new CatalogFilterOptions(
                categories,
                categoryRepository.findAvailableSizes(),
                categoryRepository.findAvailableColors()
        );
    }
}
