package br.com.pinklie.application.dto;

import java.util.UUID;

public record AddressResponse(
        UUID id,
        String cep,
        String street,
        String number,
        String neighborhood,
        String city,
        String state
) {
}
