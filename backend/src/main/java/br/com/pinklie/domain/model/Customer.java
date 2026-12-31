package br.com.pinklie.domain.model;

import java.util.UUID;

public record Customer(
        UUID id,
        String name,
        String email,
        String passwordHash,
        String whatsapp,
        String documentType,
        String document,
        String role,
        boolean active
) {
}
