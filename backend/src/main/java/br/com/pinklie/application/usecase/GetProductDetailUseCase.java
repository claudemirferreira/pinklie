package br.com.pinklie.application.usecase;

import br.com.pinklie.application.dto.ProductDetailResponse;
import br.com.pinklie.application.dto.ProductVariantResponse;
import br.com.pinklie.domain.repository.ProductRepository;

import java.util.Optional;

public class GetProductDetailUseCase {

    private final ProductRepository productRepository;

    public GetProductDetailUseCase(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Optional<ProductDetailResponse> execute(String slug) {
        return productRepository.findActiveBySlug(slug)
                .map(product -> new ProductDetailResponse(
                        product.id(),
                        product.slug(),
                        product.name(),
                        product.code(),
                        product.description(),
                        product.wholesalePrice(),
                        product.images(),
                        product.variants().stream()
                                .map(variant -> new ProductVariantResponse(
                                        variant.id(),
                                        variant.sku(),
                                        variant.color(),
                                        variant.size(),
                                        variant.stock(),
                                        variant.available()
                                ))
                                .toList()
                ));
    }
}
