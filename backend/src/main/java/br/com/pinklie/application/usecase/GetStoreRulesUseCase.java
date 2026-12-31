package br.com.pinklie.application.usecase;

import br.com.pinklie.application.dto.StoreRulesResponse;
import br.com.pinklie.domain.model.StoreSettings;
import br.com.pinklie.domain.repository.StoreSettingsRepository;

import java.util.ArrayList;
import java.util.List;

public class GetStoreRulesUseCase {

    private final StoreSettingsRepository storeSettingsRepository;

    public GetStoreRulesUseCase(StoreSettingsRepository storeSettingsRepository) {
        this.storeSettingsRepository = storeSettingsRepository;
    }

    public StoreRulesResponse execute() {
        StoreSettings settings = storeSettingsRepository.get();
        List<String> paymentMethods = new ArrayList<>();
        if (settings.pixEnabled()) {
            paymentMethods.add("PIX");
        }
        if (settings.cardEnabled()) {
            paymentMethods.add("CARD");
        }
        if (settings.boletoEnabled()) {
            paymentMethods.add("BOLETO");
        }
        return new StoreRulesResponse(
                true,
                true,
                true,
                true,
                settings.minOrder(),
                "Manaus",
                List.copyOf(paymentMethods),
                List.of("SITE", "WHATSAPP")
        );
    }
}
