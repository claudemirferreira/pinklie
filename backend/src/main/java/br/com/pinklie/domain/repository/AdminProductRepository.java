package br.com.pinklie.domain.repository;

import br.com.pinklie.domain.model.AdminProduct;
import br.com.pinklie.domain.model.AdminProductDraft;
import br.com.pinklie.domain.model.Category;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AdminProductRepository {

    List<AdminProduct> findAll();

    Optional<AdminProduct> findById(UUID id);

    Optional<Category> findCategory(UUID id);

    List<Category> listCategories();

    boolean codeTaken(String code, UUID excludeId);

    boolean slugTaken(String slug, UUID excludeId);

    boolean skuTaken(String sku, UUID excludeVariantId);

    AdminProduct create(AdminProductDraft draft);

    AdminProduct update(UUID id, AdminProductDraft draft);

    AdminProduct setActive(UUID id, boolean active);

    AdminProduct addImage(UUID id, String url);
}
