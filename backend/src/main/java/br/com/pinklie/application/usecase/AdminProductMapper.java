package br.com.pinklie.application.usecase;

import br.com.pinklie.application.dto.AdminProductRequest;
import br.com.pinklie.application.dto.AdminProductResponse;
import br.com.pinklie.application.exception.DuplicateProductException;
import br.com.pinklie.application.exception.InvalidProductException;
import br.com.pinklie.domain.model.AdminProduct;
import br.com.pinklie.domain.model.AdminProductDraft;
import br.com.pinklie.domain.repository.AdminProductRepository;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

final class AdminProductMapper {

    private AdminProductMapper() {
    }

    static AdminProductDraft toDraft(AdminProductRequest request, AdminProductRepository repository, UUID productId) {
        if (request == null || blank(request.name()) || blank(request.code()) || request.categoryId() == null) {
            throw new InvalidProductException("Informe nome, código e categoria");
        }
        if (request.wholesalePrice() == null || request.wholesalePrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidProductException("Preço de atacado inválido");
        }
        repository.findCategory(request.categoryId())
                .orElseThrow(() -> new InvalidProductException("Categoria não encontrada"));
        String code = request.code().trim().toUpperCase(Locale.ROOT);
        String slug = blank(request.slug()) ? slugify(request.name()) : slugify(request.slug());
        if (repository.codeTaken(code, productId)) {
            throw new DuplicateProductException("Código já cadastrado");
        }
        if (repository.slugTaken(slug, productId)) {
            throw new DuplicateProductException("Slug já cadastrado");
        }
        boolean active = request.active() == null || request.active();
        List<AdminProductDraft.VariantDraft> variants = variants(request, repository, code);
        if (active && variants.isEmpty()) {
            throw new InvalidProductException("Produto publicado precisa de ao menos uma variante");
        }
        List<String> images = request.imageUrls() == null ? List.of() : request.imageUrls().stream()
                .filter(url -> url != null && !url.isBlank())
                .map(String::trim)
                .toList();
        String description = blank(request.description()) ? request.name().trim() : request.description().trim();
        return new AdminProductDraft(
                request.categoryId(),
                request.name().trim(),
                slug,
                code,
                description,
                request.wholesalePrice(),
                active,
                images,
                variants
        );
    }

    static AdminProductResponse toResponse(AdminProduct product) {
        return new AdminProductResponse(
                product.id(),
                product.categoryId(),
                product.categoryName(),
                product.name(),
                product.slug(),
                product.code(),
                product.description(),
                product.wholesalePrice(),
                product.active(),
                product.images(),
                product.variants().stream()
                        .map(variant -> new AdminProductResponse.Variant(
                                variant.id(),
                                variant.sku(),
                                variant.color(),
                                variant.size(),
                                variant.stock()
                        ))
                        .toList()
        );
    }

    static String slugify(String value) {
        String normalized = Normalizer.normalize(value.trim().toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
        if (normalized.isBlank()) {
            throw new InvalidProductException("Slug inválido");
        }
        return normalized;
    }

    private static List<AdminProductDraft.VariantDraft> variants(
            AdminProductRequest request,
            AdminProductRepository repository,
            String code
    ) {
        if (request.variants() == null) {
            return List.of();
        }
        List<AdminProductDraft.VariantDraft> variants = new ArrayList<>();
        Set<String> skus = new HashSet<>();
        Set<String> grades = new HashSet<>();
        for (AdminProductRequest.Variant variant : request.variants()) {
            if (variant == null || blank(variant.color()) || blank(variant.size())) {
                throw new InvalidProductException("Informe cor e tamanho da variante");
            }
            if (variant.stock() == null || variant.stock() < 0) {
                throw new InvalidProductException("Estoque inválido");
            }
            String color = variant.color().trim();
            String size = variant.size().trim().toUpperCase(Locale.ROOT);
            String grade = color.toLowerCase(Locale.ROOT) + "|" + size;
            if (!grades.add(grade)) {
                throw new InvalidProductException("Grade duplicada");
            }
            String sku = blank(variant.sku())
                    ? code + "-" + slugify(color).toUpperCase(Locale.ROOT) + "-" + size
                    : variant.sku().trim().toUpperCase(Locale.ROOT);
            if (!skus.add(sku) || repository.skuTaken(sku, variant.id())) {
                throw new DuplicateProductException("SKU já cadastrado");
            }
            variants.add(new AdminProductDraft.VariantDraft(variant.id(), sku, color, size, variant.stock()));
        }
        return variants;
    }

    private static boolean blank(String value) {
        return value == null || value.isBlank();
    }
}
