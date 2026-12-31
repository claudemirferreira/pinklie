package br.com.pinklie.application.usecase;

import br.com.pinklie.application.dto.AdminProductResponse;
import br.com.pinklie.application.exception.ProductNotFoundException;
import br.com.pinklie.domain.repository.AdminProductRepository;
import br.com.pinklie.domain.storage.ImageStorage;

import java.util.UUID;

public class AddProductImageUseCase {

    private final AdminProductRepository productRepository;
    private final ImageStorage imageStorage;

    public AddProductImageUseCase(AdminProductRepository productRepository, ImageStorage imageStorage) {
        this.productRepository = productRepository;
        this.imageStorage = imageStorage;
    }

    public AdminProductResponse execute(UUID id, String filename, String contentType, byte[] content) {
        productRepository.findById(id).orElseThrow(ProductNotFoundException::new);
        String url = imageStorage.store(filename, contentType, content);
        return AdminProductMapper.toResponse(productRepository.addImage(id, url));
    }
}
