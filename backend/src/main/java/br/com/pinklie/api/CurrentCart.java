package br.com.pinklie.api;

import br.com.pinklie.domain.model.CartIdentity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.UUID;

final class CurrentCart {

    private CurrentCart() {
    }

    static CartIdentity identity(String cartToken) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UUID userId = authentication != null && authentication.getPrincipal() instanceof UUID id ? id : null;
        String token = cartToken == null || cartToken.isBlank() ? UUID.randomUUID().toString() : cartToken.trim();
        return new CartIdentity(userId, token);
    }
}
