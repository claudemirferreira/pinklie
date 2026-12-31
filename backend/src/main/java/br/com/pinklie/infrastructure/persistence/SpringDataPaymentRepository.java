package br.com.pinklie.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataPaymentRepository extends JpaRepository<PaymentEntity, UUID> {

    Optional<PaymentEntity> findByExternalId(String externalId);

    Optional<PaymentEntity> findFirstByOrderIdOrderByCreatedAtDesc(UUID orderId);
}
