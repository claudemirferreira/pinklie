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
        return repository.findAll().stream()
                .findFirst()
                .map(StoreSettingsEntity::getMinOrderCents)
                .orElse(50000);
    }
}
