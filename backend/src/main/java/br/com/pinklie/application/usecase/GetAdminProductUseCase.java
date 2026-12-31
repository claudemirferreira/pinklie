package br.com.pinklie.application.usecase;

import br.com.pinklie.application.dto.AdminProductResponse;
import br.com.pinklie.application.exception.ProductNotFoundException;
import br.com.pinklie.domain.repository.AdminProductRepository;

import java.util.UUID;

public class GetAdminProductUseCase {

    private final AdminProductRepository productRepository;

    public GetAdminProductUseCase(AdminProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public AdminProductResponse execute(UUID id) {
        return AdminProductMapper.toResponse(productRepository.findById(id).orElseThrow(ProductNotFoundException::new));
    }
}
