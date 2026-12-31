package br.com.pinklie.application.dto;

import java.util.UUID;

public record AdminCategoryResponse(UUID id, String name, String slug) {
}
