package br.com.pinklie.domain.model;

import java.util.List;

public record CatalogFilterOptions(
        List<Category> categories,
        List<String> sizes,
        List<String> colors
) {
}
