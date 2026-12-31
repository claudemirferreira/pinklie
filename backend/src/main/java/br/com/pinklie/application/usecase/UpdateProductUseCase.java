package br.com.pinklie.application.usecase;

import br.com.pinklie.application.dto.AdminProductRequest;
import br.com.pinklie.application.dto.AdminProductResponse;
import br.com.pinklie.application.exception.ProductNotFoundException;
import br.com.pinklie.domain.repository.AdminProductRepository;

import java.util.UUID;

public class UpdateProductUseCase {

    private final AdminProductRepository productRepository;

    public UpdateProductUseCase(AdminProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public AdminProductResponse execute(UUID id, AdminProductRequest request) {
        productRepository.findById(id).orElseThrow(ProductNotFoundException::new);
        return AdminProductMapper.toResponse(productRepository.update(id, AdminProductMapper.toDraft(request, productRepository, id)));
    }
}
