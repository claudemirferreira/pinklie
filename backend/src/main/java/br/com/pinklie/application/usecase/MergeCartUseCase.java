package br.com.pinklie.application.usecase;

import br.com.pinklie.application.dto.CartResponse;
import br.com.pinklie.domain.policy.MinOrderPolicy;
import br.com.pinklie.domain.repository.CartRepository;
import br.com.pinklie.domain.repository.StoreSettingsRepository;

import java.util.UUID;

public class MergeCartUseCase {

    private final CartRepository cartRepository;
    private final StoreSettingsRepository storeSettingsRepository;
    private final MinOrderPolicy minOrderPolicy = new MinOrderPolicy();

    public MergeCartUseCase(CartRepository cartRepository, StoreSettingsRepository storeSettingsRepository) {
        this.cartRepository = cartRepository;
        this.storeSettingsRepository = storeSettingsRepository;
    }

    public CartResponse execute(UUID userId, String anonymousToken) {
        var merged = cartRepository.mergeAnonymousIntoUser(anonymousToken, userId);
        return CartMapper.toResponse(merged, storeSettingsRepository, minOrderPolicy);
    }
}
