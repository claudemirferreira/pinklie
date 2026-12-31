package br.com.pinklie.application.usecase;

import br.com.pinklie.application.dto.CartResponse;
import br.com.pinklie.application.exception.InsufficientStockException;
import br.com.pinklie.application.exception.VariantUnavailableException;
import br.com.pinklie.domain.model.CartIdentity;
import br.com.pinklie.domain.policy.MinOrderPolicy;
import br.com.pinklie.domain.repository.CartRepository;
import br.com.pinklie.domain.repository.StoreSettingsRepository;
import br.com.pinklie.domain.repository.VariantOfferRepository;

import java.util.UUID;

public class AddCartItemUseCase {

    private final CartRepository cartRepository;
    private final VariantOfferRepository variantOfferRepository;
    private final StoreSettingsRepository storeSettingsRepository;
    private final MinOrderPolicy minOrderPolicy = new MinOrderPolicy();

    public AddCartItemUseCase(
            CartRepository cartRepository,
            VariantOfferRepository variantOfferRepository,
            StoreSettingsRepository storeSettingsRepository
    ) {
        this.cartRepository = cartRepository;
        this.variantOfferRepository = variantOfferRepository;
        this.storeSettingsRepository = storeSettingsRepository;
    }

    public CartResponse execute(CartIdentity identity, UUID variantId, int quantity) {
        var offer = variantOfferRepository.findByVariantId(variantId)
                .filter(item -> item.productActive() && item.stock() > 0)
                .orElseThrow(VariantUnavailableException::new);
        var cart = CartLocator.resolve(cartRepository, identity);
        int current = cart.items().stream()
                .filter(item -> item.variantId().equals(variantId))
                .mapToInt(item -> item.quantity())
                .findFirst()
                .orElse(0);
        int nextQuantity = current + quantity;
        if (nextQuantity > offer.stock()) {
            throw new InsufficientStockException(offer.stock());
        }
        var updated = cartRepository.saveItem(cart.id(), variantId, nextQuantity);
        return CartMapper.toResponse(updated, storeSettingsRepository, minOrderPolicy);
    }
}
