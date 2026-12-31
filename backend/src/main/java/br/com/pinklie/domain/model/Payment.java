package br.com.pinklie.domain.model;

import java.time.OffsetDateTime;
import java.util.UUID;

public record Payment(
        UUID id,
        UUID orderId,
        String method,
        String status,
        String externalId,
        String qrCode,
        String qrCodeBase64,
        String digitableLine,
        OffsetDateTime expiresAt,
        String payload
) {
}
