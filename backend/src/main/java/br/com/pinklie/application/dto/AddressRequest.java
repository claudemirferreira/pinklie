package br.com.pinklie.application.dto;

import jakarta.validation.constraints.NotBlank;

public record AddressRequest(
        @NotBlank String cep,
        @NotBlank String street,
        @NotBlank String number,
        @NotBlank String neighborhood,
        @NotBlank String city,
        @NotBlank String state
) {
}
