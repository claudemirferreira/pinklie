package br.com.pinklie.application.dto;

import java.util.UUID;

public record CustomerSummaryResponse(
        UUID id,
        String name,
        String email,
        String whatsapp,
        String documentType,
        String document
) {
}
