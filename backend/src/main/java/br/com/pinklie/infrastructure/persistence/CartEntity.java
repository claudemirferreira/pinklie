package br.com.pinklie.infrastructure.persistence;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "carts")
public class CartEntity {

    @Id
    private UUID id;

    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "anonymous_token")
    private String anonymousToken;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<CartItemEntity> items = new LinkedHashSet<>();

    public static CartEntity anonymous(String token) {
        CartEntity cart = new CartEntity();
        cart.id = UUID.randomUUID();
        cart.anonymousToken = token;
        cart.createdAt = OffsetDateTime.now();
        cart.updatedAt = cart.createdAt;
        return cart;
    }

    public static CartEntity forUser(UUID userId) {
        CartEntity cart = new CartEntity();
        cart.id = UUID.randomUUID();
        cart.userId = userId;
        cart.createdAt = OffsetDateTime.now();
        cart.updatedAt = cart.createdAt;
        return cart;
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getAnonymousToken() {
        return anonymousToken;
    }

    public Set<CartItemEntity> getItems() {
        return items;
    }

    public void touch() {
        this.updatedAt = OffsetDateTime.now();
    }
}
