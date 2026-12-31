package br.com.pinklie.application.usecase;

import br.com.pinklie.application.dto.CartResponse;
import br.com.pinklie.application.exception.CartItemNotFoundException;
import br.com.pinklie.domain.model.CartIdentity;
import br.com.pinklie.domain.policy.MinOrderPolicy;
import br.com.pinklie.domain.repository.CartRepository;
import br.com.pinklie.domain.repository.StoreSettingsRepository;

import java.util.UUID;

public class RemoveCartItemUseCase {

    private final CartRepository cartRepository;
    private final StoreSettingsRepository storeSettingsRepository;
    private final MinOrderPolicy minOrderPolicy = new MinOrderPolicy();

    public RemoveCartItemUseCase(CartRepository cartRepository, StoreSettingsRepository storeSettingsRepository) {
        this.cartRepository = cartRepository;
        this.storeSettingsRepository = storeSettingsRepository;
    }

    public CartResponse execute(CartIdentity identity, UUID itemId) {
        var cart = CartLocator.resolve(cartRepository, identity);
        boolean exists = cart.items().stream().anyMatch(item -> item.id().equals(itemId));
        if (!exists) {
            throw new CartItemNotFoundException();
        }
        var updated = cartRepository.removeItem(cart.id(), itemId);
        return CartMapper.toResponse(updated, storeSettingsRepository, minOrderPolicy);
    }
}
