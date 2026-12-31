package br.com.pinklie.application.usecase;

import br.com.pinklie.application.dto.AdminProductResponse;
import br.com.pinklie.application.exception.InvalidProductException;
import br.com.pinklie.application.exception.ProductNotFoundException;
import br.com.pinklie.domain.model.AdminProduct;
import br.com.pinklie.domain.repository.AdminProductRepository;

import java.util.UUID;

public class SetProductActivationUseCase {

    private final AdminProductRepository productRepository;

    public SetProductActivationUseCase(AdminProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public AdminProductResponse execute(UUID id, boolean active) {
        AdminProduct product = productRepository.findById(id).orElseThrow(ProductNotFoundException::new);
        if (active && product.variants().isEmpty()) {
            throw new InvalidProductException("Produto publicado precisa de ao menos uma variante");
        }
        return AdminProductMapper.toResponse(productRepository.setActive(id, active));
    }
}
