package br.com.pinklie.application.usecase;

import br.com.pinklie.domain.model.Cart;
import br.com.pinklie.domain.model.CartIdentity;
import br.com.pinklie.domain.repository.CartRepository;

final class CartLocator {

    private CartLocator() {
    }

    static Cart resolve(CartRepository cartRepository, CartIdentity identity) {
        if (identity.authenticated()) {
            return cartRepository.getOrCreateForUser(identity.userId());
        }
        return cartRepository.getOrCreateAnonymous(identity.anonymousToken());
    }
}
