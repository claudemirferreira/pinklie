package br.com.pinklie.application.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record PaymentResponse(
        UUID paymentId,
        String method,
        String status,
        String qrCode,
        String qrCodeBase64,
        String digitableLine,
        OffsetDateTime expiresAt,
        String orderStatus
) {
}
