package br.com.pinklie.infrastructure.persistence;

import br.com.pinklie.domain.model.Payment;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "payments")
public class PaymentEntity {

    @Id
    private UUID id;

    @Column(name = "order_id", nullable = false)
    private UUID orderId;

    @Column(nullable = false)
    private String method;

    @Column(nullable = false)
    private String status;

    @Column(name = "external_id", nullable = false, unique = true)
    private String externalId;

    @Column(name = "qr_code")
    private String qrCode;

    @Column(name = "qr_code_base64")
    private String qrCodeBase64;

    @Column(name = "digitable_line")
    private String digitableLine;

    @Column(name = "expires_at")
    private OffsetDateTime expiresAt;

    @Column
    private String payload;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    public static PaymentEntity fromDomain(Payment payment) {
        PaymentEntity entity = new PaymentEntity();
        entity.id = payment.id();
        entity.orderId = payment.orderId();
        entity.method = payment.method();
        entity.status = payment.status();
        entity.externalId = payment.externalId();
        entity.qrCode = payment.qrCode();
        entity.qrCodeBase64 = payment.qrCodeBase64();
        entity.digitableLine = payment.digitableLine();
        entity.expiresAt = payment.expiresAt();
        entity.payload = payment.payload();
        entity.createdAt = OffsetDateTime.now();
        return entity;
    }

    public Payment toDomain() {
        return new Payment(id, orderId, method, status, externalId, qrCode, qrCodeBase64, digitableLine, expiresAt, payload);
    }
}
