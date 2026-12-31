package br.com.pinklie.infrastructure.persistence;

import br.com.pinklie.domain.model.CatalogSearchCriteria;
import br.com.pinklie.domain.model.ProductDetail;
import br.com.pinklie.domain.model.ProductSummary;
import br.com.pinklie.domain.model.ProductVariant;
import br.com.pinklie.domain.repository.ProductRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Component
public class ProductRepositoryAdapter implements ProductRepository {

    private final SpringDataProductRepository springDataProductRepository;

    public ProductRepositoryAdapter(SpringDataProductRepository springDataProductRepository) {
        this.springDataProductRepository = springDataProductRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductSummary> searchActive(CatalogSearchCriteria criteria) {
        return springDataProductRepository.searchActive(
                        blankToEmpty(criteria.query()),
                        blankToEmpty(criteria.categorySlug()),
                        blankToEmpty(criteria.size()),
                        blankToEmpty(criteria.color()),
                        criteria.minPrice(),
                        criteria.maxPrice()
                ).stream()
                .map(this::toSummary)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProductDetail> findActiveBySlug(String slug) {
        return springDataProductRepository.findActiveBySlug(slug).map(this::toDetail);
    }

    private ProductSummary toSummary(ProductEntity product) {
        String imageUrl = product.getImages().stream()
                .min(Comparator.comparingInt(ProductImageEntity::getSortOrder))
                .map(ProductImageEntity::getUrl)
                .orElse(null);
        boolean available = product.getVariants().stream().anyMatch(variant -> variant.getStock() > 0);
        return new ProductSummary(
                product.getId(),
                product.getSlug(),
                product.getName(),
                product.getCode(),
                product.getWholesalePrice(),
                imageUrl,
                available
        );
    }

    private ProductDetail toDetail(ProductEntity product) {
        List<String> images = product.getImages().stream()
                .sorted(Comparator.comparingInt(ProductImageEntity::getSortOrder))
                .map(ProductImageEntity::getUrl)
                .toList();
        List<ProductVariant> variants = product.getVariants().stream()
                .sorted(Comparator.comparing(ProductVariantEntity::getColor).thenComparing(ProductVariantEntity::getSize))
                .map(variant -> new ProductVariant(
                        variant.getId(),
                        variant.getSku(),
                        variant.getColor(),
                        variant.getSize(),
                        variant.getStock()
                ))
                .toList();
        return new ProductDetail(
                product.getId(),
                product.getSlug(),
                product.getName(),
                product.getCode(),
                product.getDescription(),
                product.getWholesalePrice(),
                images,
                variants
        );
    }

    private String blankToEmpty(String value) {
        return value == null || value.isBlank() ? "" : value.trim();
    }
}
