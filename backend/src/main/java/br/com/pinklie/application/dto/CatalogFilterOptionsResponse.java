package br.com.pinklie.application.dto;

import java.util.List;

public record CatalogFilterOptionsResponse(
        List<CategoryResponse> categories,
        List<String> sizes,
        List<String> colors
) {
}
