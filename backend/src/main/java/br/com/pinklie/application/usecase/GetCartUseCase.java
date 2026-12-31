package br.com.pinklie.application.usecase;

import br.com.pinklie.application.dto.CartResponse;
import br.com.pinklie.domain.model.CartIdentity;
import br.com.pinklie.domain.policy.MinOrderPolicy;
import br.com.pinklie.domain.repository.CartRepository;
import br.com.pinklie.domain.repository.StoreSettingsRepository;

public class GetCartUseCase {

    private final CartRepository cartRepository;
    private final StoreSettingsRepository storeSettingsRepository;
    private final MinOrderPolicy minOrderPolicy = new MinOrderPolicy();

    public GetCartUseCase(CartRepository cartRepository, StoreSettingsRepository storeSettingsRepository) {
        this.cartRepository = cartRepository;
        this.storeSettingsRepository = storeSettingsRepository;
    }

    public CartResponse execute(CartIdentity identity) {
        return CartMapper.toResponse(
                CartLocator.resolve(cartRepository, identity),
                storeSettingsRepository,
                minOrderPolicy
        );
    }
}
