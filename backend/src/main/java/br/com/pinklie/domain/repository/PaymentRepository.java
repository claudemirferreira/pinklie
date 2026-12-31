package br.com.pinklie.domain.repository;

import br.com.pinklie.domain.model.Payment;

import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository {

    Payment save(Payment payment);

    Optional<Payment> findByExternalId(String externalId);

    Optional<Payment> findLatestByOrderId(UUID orderId);
}
