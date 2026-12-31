package br.com.pinklie.application.usecase;

import br.com.pinklie.application.dto.CartItemResponse;
import br.com.pinklie.application.dto.CartResponse;
import br.com.pinklie.domain.model.Cart;
import br.com.pinklie.domain.policy.MinOrderPolicy;
import br.com.pinklie.domain.repository.StoreSettingsRepository;

final class CartMapper {

    private CartMapper() {
    }

    static CartResponse toResponse(Cart cart, StoreSettingsRepository settings, MinOrderPolicy policy) {
        var min = policy.evaluate(cart.subtotal(), settings.minOrderCents());
        return new CartResponse(
                cart.id(),
                cart.anonymousToken(),
                cart.items().stream()
                        .map(item -> new CartItemResponse(
                                item.id(),
                                item.variantId(),
                                item.productName(),
                                item.slug(),
                                item.color(),
                                item.size(),
                                item.quantity(),
                                item.unitPrice(),
                                item.lineTotal(),
                                item.stock()
                        ))
                        .toList(),
                min.subtotal(),
                min.minOrder(),
                min.missingToMinOrder(),
                min.minOrderReached()
        );
    }
}
