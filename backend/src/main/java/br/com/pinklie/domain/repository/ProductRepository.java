package br.com.pinklie.domain.repository;

import br.com.pinklie.domain.model.CatalogSearchCriteria;
import br.com.pinklie.domain.model.ProductDetail;
import br.com.pinklie.domain.model.ProductSummary;

import java.util.List;
import java.util.Optional;

public interface ProductRepository {

    List<ProductSummary> searchActive(CatalogSearchCriteria criteria);

    Optional<ProductDetail> findActiveBySlug(String slug);
}
