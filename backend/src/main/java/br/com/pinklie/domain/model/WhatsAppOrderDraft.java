package br.com.pinklie.domain.model;

import java.util.UUID;

public record WhatsAppOrderDraft(
        UUID userId,
        String customerName,
        String customerWhatsapp,
        String cep,
        String street,
        String number,
        String neighborhood,
        String city,
        String state
) {
}
