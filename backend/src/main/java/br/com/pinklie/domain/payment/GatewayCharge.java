package br.com.pinklie.domain.payment;

import java.time.OffsetDateTime;

public record GatewayCharge(
        String externalId,
        String status,
        String qrCode,
        String qrCodeBase64,
        String digitableLine,
        OffsetDateTime expiresAt,
        String payload
) {
}
