package br.com.pinklie.application.dto;

import java.util.UUID;

public record CategoryResponse(UUID id, String name, String slug) {
}
