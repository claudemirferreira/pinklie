package br.com.pinklie.application.usecase;

import br.com.pinklie.application.dto.StoreSettingsResponse;
import br.com.pinklie.domain.model.StoreSettings;
import br.com.pinklie.domain.repository.StoreSettingsRepository;

public class GetStoreSettingsUseCase {

    private final StoreSettingsRepository storeSettingsRepository;

    public GetStoreSettingsUseCase(StoreSettingsRepository storeSettingsRepository) {
        this.storeSettingsRepository = storeSettingsRepository;
    }

    public StoreSettingsResponse execute() {
        return toResponse(storeSettingsRepository.get());
    }

    static StoreSettingsResponse toResponse(StoreSettings settings) {
        return new StoreSettingsResponse(
                settings.minOrder(),
                settings.manausShipping(),
                settings.manausDeadlineDays(),
                settings.whatsappNumber(),
                settings.pixEnabled(),
                settings.cardEnabled(),
                settings.boletoEnabled()
        );
    }
}
