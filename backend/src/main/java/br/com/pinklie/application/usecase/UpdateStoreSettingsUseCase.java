package br.com.pinklie.application.usecase;

import br.com.pinklie.application.dto.StoreSettingsRequest;
import br.com.pinklie.application.dto.StoreSettingsResponse;
import br.com.pinklie.application.exception.InvalidSettingsException;
import br.com.pinklie.application.exception.PaymentMethodsRequiredException;
import br.com.pinklie.domain.model.StoreSettings;
import br.com.pinklie.domain.repository.StoreSettingsRepository;

import java.math.BigDecimal;

public class UpdateStoreSettingsUseCase {

    private final StoreSettingsRepository storeSettingsRepository;

    public UpdateStoreSettingsUseCase(StoreSettingsRepository storeSettingsRepository) {
        this.storeSettingsRepository = storeSettingsRepository;
    }

    public StoreSettingsResponse execute(StoreSettingsRequest request) {
        if (request == null || request.minOrder() == null || request.minOrder().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidSettingsException("Mínimo deve ser maior que zero");
        }
        if (request.manausShipping() == null || request.manausShipping().compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidSettingsException("Frete inválido");
        }
        if (request.manausDeadlineDays() == null || request.manausDeadlineDays() < 1) {
            throw new InvalidSettingsException("Prazo inválido");
        }
        if (request.whatsappNumber() == null || request.whatsappNumber().isBlank()) {
            throw new InvalidSettingsException("Informe o WhatsApp da loja");
        }
        boolean pix = Boolean.TRUE.equals(request.pixEnabled());
        boolean card = Boolean.TRUE.equals(request.cardEnabled());
        boolean boleto = Boolean.TRUE.equals(request.boletoEnabled());
        if (!pix && !card && !boleto) {
            throw new PaymentMethodsRequiredException();
        }
        StoreSettings settings = new StoreSettings(
                request.minOrder(),
                request.manausShipping(),
                request.manausDeadlineDays(),
                request.whatsappNumber().replaceAll("\\D", ""),
                pix,
                card,
                boleto
        );
        storeSettingsRepository.save(settings);
        return GetStoreSettingsUseCase.toResponse(storeSettingsRepository.get());
    }
}
