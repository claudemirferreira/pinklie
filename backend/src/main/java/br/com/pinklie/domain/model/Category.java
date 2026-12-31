package br.com.pinklie.domain.model;

import java.util.UUID;

public record Category(UUID id, String name, String slug) {
}
