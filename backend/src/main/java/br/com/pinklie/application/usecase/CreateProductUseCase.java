package br.com.pinklie.application.usecase;

import br.com.pinklie.application.dto.AdminProductRequest;
import br.com.pinklie.application.dto.AdminProductResponse;
import br.com.pinklie.domain.repository.AdminProductRepository;

public class CreateProductUseCase {

    private final AdminProductRepository productRepository;

    public CreateProductUseCase(AdminProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public AdminProductResponse execute(AdminProductRequest request) {
        return AdminProductMapper.toResponse(productRepository.create(AdminProductMapper.toDraft(request, productRepository, null)));
    }
}
