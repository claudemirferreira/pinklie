package br.com.pinklie.application.usecase;

import br.com.pinklie.application.exception.MinOrderNotReachedException;
import br.com.pinklie.domain.model.CartIdentity;
import br.com.pinklie.domain.policy.MinOrderPolicy;
import br.com.pinklie.domain.repository.CartRepository;
import br.com.pinklie.domain.repository.StoreSettingsRepository;

public class AssertMinOrderUseCase {

    private final CartRepository cartRepository;
    private final StoreSettingsRepository storeSettingsRepository;
    private final MinOrderPolicy minOrderPolicy = new MinOrderPolicy();

    public AssertMinOrderUseCase(CartRepository cartRepository, StoreSettingsRepository storeSettingsRepository) {
        this.cartRepository = cartRepository;
        this.storeSettingsRepository = storeSettingsRepository;
    }

    public void execute(CartIdentity identity) {
        var cart = CartLocator.resolve(cartRepository, identity);
        var result = minOrderPolicy.evaluate(cart.subtotal(), storeSettingsRepository.minOrderCents());
        if (!result.minOrderReached()) {
            throw new MinOrderNotReachedException(result.missingToMinOrder());
        }
    }
}
