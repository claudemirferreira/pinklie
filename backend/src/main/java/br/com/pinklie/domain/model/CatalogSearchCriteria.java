package br.com.pinklie.domain.model;

import java.math.BigDecimal;

public record CatalogSearchCriteria(
        String query,
        String categorySlug,
        String size,
        String color,
        BigDecimal minPrice,
        BigDecimal maxPrice
) {
    public static CatalogSearchCriteria empty() {
        return new CatalogSearchCriteria(null, null, null, null, null, null);
    }
}
