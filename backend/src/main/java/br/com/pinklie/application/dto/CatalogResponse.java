package br.com.pinklie.application.dto;

import java.util.List;

public record CatalogResponse(List<ProductCardResponse> items) {
}
