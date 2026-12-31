package br.com.pinklie.infrastructure.persistence;

import br.com.pinklie.application.exception.ProductNotFoundException;
import br.com.pinklie.domain.model.AdminProduct;
import br.com.pinklie.domain.model.AdminProductDraft;
import br.com.pinklie.domain.model.Category;
import br.com.pinklie.domain.repository.AdminProductRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class AdminProductRepositoryAdapter implements AdminProductRepository {

    private final SpringDataProductRepository productRepository;
    private final SpringDataCategoryRepository categoryRepository;
    private final SpringDataProductVariantAdminRepository variantRepository;

    public AdminProductRepositoryAdapter(
            SpringDataProductRepository productRepository,
            SpringDataCategoryRepository categoryRepository,
            SpringDataProductVariantAdminRepository variantRepository
    ) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.variantRepository = variantRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdminProduct> findAll() {
        return productRepository.findAllDetailed().stream().map(this::toAdmin).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AdminProduct> findById(UUID id) {
        return productRepository.findDetailedById(id).map(this::toAdmin);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Category> findCategory(UUID id) {
        return categoryRepository.findById(id)
                .map(category -> new Category(category.getId(), category.getName(), category.getSlug()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Category> listCategories() {
        return categoryRepository.findByActiveTrueOrderByNameAsc().stream()
                .map(category -> new Category(category.getId(), category.getName(), category.getSlug()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean codeTaken(String code, UUID excludeId) {
        return excludeId == null
                ? productRepository.existsByCodeIgnoreCase(code)
                : productRepository.existsByCodeIgnoreCaseAndIdNot(code, excludeId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean slugTaken(String slug, UUID excludeId) {
        return excludeId == null
                ? productRepository.existsBySlugIgnoreCase(slug)
                : productRepository.existsBySlugIgnoreCaseAndIdNot(slug, excludeId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean skuTaken(String sku, UUID excludeVariantId) {
        return excludeVariantId == null
                ? variantRepository.existsBySkuIgnoreCase(sku)
                : variantRepository.existsBySkuIgnoreCaseAndIdNot(sku, excludeVariantId);
    }

    @Override
    @Transactional
    public AdminProduct create(AdminProductDraft draft) {
        CategoryEntity category = categoryRepository.findById(draft.categoryId()).orElseThrow();
        ProductEntity product = new ProductEntity();
        product.setId(UUID.randomUUID());
        apply(product, category, draft);
        int order = 1;
        for (String url : draft.imageUrls()) {
            product.getImages().add(ProductImageEntity.create(product, url, order++));
        }
        for (AdminProductDraft.VariantDraft variant : draft.variants()) {
            product.getVariants().add(ProductVariantEntity.create(
                    product,
                    variant.sku(),
                    variant.color(),
                    variant.size(),
                    variant.stock()
            ));
        }
        return toAdmin(productRepository.save(product));
    }

    @Override
    @Transactional
    public AdminProduct update(UUID id, AdminProductDraft draft) {
        ProductEntity product = productRepository.findDetailedById(id).orElseThrow(ProductNotFoundException::new);
        CategoryEntity category = categoryRepository.findById(draft.categoryId()).orElseThrow();
        apply(product, category, draft);
        Map<UUID, ProductVariantEntity> current = product.getVariants().stream()
                .collect(Collectors.toMap(ProductVariantEntity::getId, Function.identity()));
        for (AdminProductDraft.VariantDraft variant : draft.variants()) {
            if (variant.id() != null && current.containsKey(variant.id())) {
                ProductVariantEntity existing = current.get(variant.id());
                existing.setSku(variant.sku());
                existing.setColor(variant.color());
                existing.setSize(variant.size());
                existing.setStock(variant.stock());
            } else {
                product.getVariants().add(ProductVariantEntity.create(
                        product,
                        variant.sku(),
                        variant.color(),
                        variant.size(),
                        variant.stock()
                ));
            }
        }
        return toAdmin(productRepository.save(product));
    }

    @Override
    @Transactional
    public AdminProduct setActive(UUID id, boolean active) {
        ProductEntity product = productRepository.findDetailedById(id).orElseThrow(ProductNotFoundException::new);
        product.setActive(active);
        return toAdmin(productRepository.save(product));
    }

    @Override
    @Transactional
    public AdminProduct addImage(UUID id, String url) {
        ProductEntity product = productRepository.findDetailedById(id).orElseThrow(ProductNotFoundException::new);
        int next = product.getImages().stream().mapToInt(ProductImageEntity::getSortOrder).max().orElse(0) + 1;
        product.getImages().add(ProductImageEntity.create(product, url, next));
        return toAdmin(productRepository.save(product));
    }

    private void apply(ProductEntity product, CategoryEntity category, AdminProductDraft draft) {
        product.setCategory(category);
        product.setName(draft.name());
        product.setSlug(draft.slug());
        product.setCode(draft.code());
        product.setDescription(draft.description());
        product.setWholesalePrice(draft.wholesalePrice());
        product.setActive(draft.active());
    }

    private AdminProduct toAdmin(ProductEntity product) {
        return new AdminProduct(
                product.getId(),
                product.getCategory().getId(),
                product.getCategory().getName(),
                product.getName(),
                product.getSlug(),
                product.getCode(),
                product.getDescription(),
                product.getWholesalePrice(),
                product.isActive(),
                product.getImages().stream()
                        .sorted(Comparator.comparingInt(ProductImageEntity::getSortOrder))
                        .map(ProductImageEntity::getUrl)
                        .toList(),
                product.getVariants().stream()
                        .sorted(Comparator.comparing(ProductVariantEntity::getColor).thenComparing(ProductVariantEntity::getSize))
                        .map(variant -> new AdminProduct.Variant(
                                variant.getId(),
                                variant.getSku(),
                                variant.getColor(),
                                variant.getSize(),
                                variant.getStock()
                        ))
                        .toList()
        );
    }
}
