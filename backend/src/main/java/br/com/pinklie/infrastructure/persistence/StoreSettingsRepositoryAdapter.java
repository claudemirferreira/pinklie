package br.com.pinklie.infrastructure.persistence;

import br.com.pinklie.domain.repository.StoreSettingsRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class StoreSettingsRepositoryAdapter implements StoreSettingsRepository {

    private final SpringDataStoreSettingsRepository repository;

    public StoreSettingsRepositoryAdapter(SpringDataStoreSettingsRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public int minOrderCents() {
        return settings().map(StoreSettingsEntity::getMinOrderCents).orElse(50000);
    }

    @Override
    @Transactional(readOnly = true)
    public int manausShippingCents() {
        return settings().map(StoreSettingsEntity::getManausShippingCents).orElse(2500);
    }

    @Override
    @Transactional(readOnly = true)
    public int manausDeadlineDays() {
        return settings().map(StoreSettingsEntity::getManausDeadlineDays).orElse(2);
    }

    private java.util.Optional<StoreSettingsEntity> settings() {
        return repository.findAll().stream().findFirst();
    }
}
