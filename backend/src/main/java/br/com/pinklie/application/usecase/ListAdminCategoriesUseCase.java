package br.com.pinklie.application.usecase;

import br.com.pinklie.application.dto.AdminCategoryResponse;
import br.com.pinklie.domain.repository.AdminProductRepository;

import java.util.List;

public class ListAdminCategoriesUseCase {

    private final AdminProductRepository productRepository;

    public ListAdminCategoriesUseCase(AdminProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<AdminCategoryResponse> execute() {
        return productRepository.listCategories().stream()
                .map(category -> new AdminCategoryResponse(category.id(), category.name(), category.slug()))
                .toList();
    }
}
