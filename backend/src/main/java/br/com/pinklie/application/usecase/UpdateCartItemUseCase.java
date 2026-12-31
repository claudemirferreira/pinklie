package br.com.pinklie.application.usecase;

import br.com.pinklie.application.dto.CartResponse;
import br.com.pinklie.application.exception.CartItemNotFoundException;
import br.com.pinklie.application.exception.InsufficientStockException;
import br.com.pinklie.domain.model.CartIdentity;
import br.com.pinklie.domain.model.CartItem;
import br.com.pinklie.domain.policy.MinOrderPolicy;
import br.com.pinklie.domain.repository.CartRepository;
import br.com.pinklie.domain.repository.StoreSettingsRepository;
import br.com.pinklie.domain.repository.VariantOfferRepository;

import java.util.UUID;

public class UpdateCartItemUseCase {

    private final CartRepository cartRepository;
    private final VariantOfferRepository variantOfferRepository;
    private final StoreSettingsRepository storeSettingsRepository;
    private final MinOrderPolicy minOrderPolicy = new MinOrderPolicy();

    public UpdateCartItemUseCase(
            CartRepository cartRepository,
            VariantOfferRepository variantOfferRepository,
            StoreSettingsRepository storeSettingsRepository
    ) {
        this.cartRepository = cartRepository;
        this.variantOfferRepository = variantOfferRepository;
        this.storeSettingsRepository = storeSettingsRepository;
    }

    public CartResponse execute(CartIdentity identity, UUID itemId, int quantity) {
        var cart = CartLocator.resolve(cartRepository, identity);
        CartItem item = cart.items().stream()
                .filter(cartItem -> cartItem.id().equals(itemId))
                .findFirst()
                .orElseThrow(CartItemNotFoundException::new);
        if (quantity == 0) {
            var updated = cartRepository.removeItem(cart.id(), itemId);
            return CartMapper.toResponse(updated, storeSettingsRepository, minOrderPolicy);
        }
        var offer = variantOfferRepository.findByVariantId(item.variantId())
                .orElseThrow(CartItemNotFoundException::new);
        if (quantity > offer.stock()) {
            throw new InsufficientStockException(offer.stock());
        }
        var updated = cartRepository.updateItemQuantity(cart.id(), itemId, quantity);
        return CartMapper.toResponse(updated, storeSettingsRepository, minOrderPolicy);
    }
}
