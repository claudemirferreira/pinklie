package br.com.pinklie.application.usecase;

import br.com.pinklie.application.dto.StoreContactResponse;
import br.com.pinklie.domain.repository.StoreSettingsRepository;

public class GetStoreContactUseCase {

    private final StoreSettingsRepository storeSettingsRepository;

    public GetStoreContactUseCase(StoreSettingsRepository storeSettingsRepository) {
        this.storeSettingsRepository = storeSettingsRepository;
    }

    public StoreContactResponse execute() {
        String number = storeSettingsRepository.whatsappNumber();
        return new StoreContactResponse(number == null ? "" : number.trim());
    }
}
