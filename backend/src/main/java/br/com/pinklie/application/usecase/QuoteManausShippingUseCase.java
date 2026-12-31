package br.com.pinklie.application.usecase;

import br.com.pinklie.application.dto.ShippingQuoteRequest;
import br.com.pinklie.application.dto.ShippingQuoteResponse;
import br.com.pinklie.domain.repository.StoreSettingsRepository;

import java.math.BigDecimal;

public class QuoteManausShippingUseCase {

    private final ValidateManausAddressUseCase validateManausAddressUseCase;
    private final StoreSettingsRepository storeSettingsRepository;

    public QuoteManausShippingUseCase(
            ValidateManausAddressUseCase validateManausAddressUseCase,
            StoreSettingsRepository storeSettingsRepository
    ) {
        this.validateManausAddressUseCase = validateManausAddressUseCase;
        this.storeSettingsRepository = storeSettingsRepository;
    }

    public ShippingQuoteResponse execute(ShippingQuoteRequest request) {
        validateManausAddressUseCase.execute(request.cep(), request.city(), request.state());
        return new ShippingQuoteResponse(
                true,
                "Manaus",
                BigDecimal.valueOf(storeSettingsRepository.manausShippingCents(), 2),
                storeSettingsRepository.manausDeadlineDays()
        );
    }
}
