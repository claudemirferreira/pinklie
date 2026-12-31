package br.com.pinklie.application.usecase;

import br.com.pinklie.application.dto.AdminProductResponse;
import br.com.pinklie.domain.repository.AdminProductRepository;

import java.util.List;

public class ListAdminProductsUseCase {

    private final AdminProductRepository productRepository;

    public ListAdminProductsUseCase(AdminProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<AdminProductResponse> execute() {
        return productRepository.findAll().stream().map(AdminProductMapper::toResponse).toList();
    }
}
