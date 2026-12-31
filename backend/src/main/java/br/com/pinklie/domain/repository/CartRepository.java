package br.com.pinklie.domain.repository;

import br.com.pinklie.domain.model.Cart;

import java.util.Optional;
import java.util.UUID;

public interface CartRepository {

    Cart getOrCreateAnonymous(String anonymousToken);

    Optional<Cart> findByUserId(UUID userId);

    Cart getOrCreateForUser(UUID userId);

    Cart saveItem(UUID cartId, UUID variantId, int quantity);

    Cart updateItemQuantity(UUID cartId, UUID itemId, int quantity);

    Cart removeItem(UUID cartId, UUID itemId);

    Cart mergeAnonymousIntoUser(String anonymousToken, UUID userId);

    Optional<Cart> findById(UUID cartId);

    Cart clearItems(UUID cartId);
}
