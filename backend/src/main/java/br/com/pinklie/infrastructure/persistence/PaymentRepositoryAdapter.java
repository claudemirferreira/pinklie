package br.com.pinklie.infrastructure.persistence;

import br.com.pinklie.domain.model.Payment;
import br.com.pinklie.domain.repository.PaymentRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Component
public class PaymentRepositoryAdapter implements PaymentRepository {

    private final SpringDataPaymentRepository repository;

    public PaymentRepositoryAdapter(SpringDataPaymentRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public Payment save(Payment payment) {
        return repository.save(PaymentEntity.fromDomain(payment)).toDomain();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Payment> findByExternalId(String externalId) {
        return repository.findByExternalId(externalId).map(PaymentEntity::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Payment> findLatestByOrderId(UUID orderId) {
        return repository.findFirstByOrderIdOrderByCreatedAtDesc(orderId).map(PaymentEntity::toDomain);
    }
}
