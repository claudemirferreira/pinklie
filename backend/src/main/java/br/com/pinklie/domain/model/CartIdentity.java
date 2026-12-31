package br.com.pinklie.domain.model;

import java.util.UUID;

public record CartIdentity(UUID userId, String anonymousToken) {

    public boolean authenticated() {
        return userId != null;
    }
}
