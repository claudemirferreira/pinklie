package br.com.pinklie.domain.model;

import java.util.UUID;

public record Address(
        UUID id,
        UUID userId,
        String cep,
        String street,
        String number,
        String neighborhood,
        String city,
        String state
) {
}
