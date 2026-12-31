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

    @Override
    @Transactional(readOnly = true)
    public boolean pixEnabled() {
        return settings().map(StoreSettingsEntity::isPixEnabled).orElse(true);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean cardEnabled() {
        return settings().map(StoreSettingsEntity::isCardEnabled).orElse(true);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean boletoEnabled() {
        return settings().map(StoreSettingsEntity::isBoletoEnabled).orElse(true);
    }

    @Override
    @Transactional(readOnly = true)
    public int pixExpiresMinutes() {
        return settings().map(StoreSettingsEntity::getPixExpiresMinutes).orElse(30);
    }

    @Override
    @Transactional(readOnly = true)
    public int boletoDueDays() {
        return settings().map(StoreSettingsEntity::getBoletoDueDays).orElse(3);
    }

    @Override
    @Transactional(readOnly = true)
    public String whatsappNumber() {
        return settings().map(StoreSettingsEntity::getWhatsappNumber).orElse("");
    }

    private java.util.Optional<StoreSettingsEntity> settings() {
        return repository.findAll().stream().findFirst();
    }
}
