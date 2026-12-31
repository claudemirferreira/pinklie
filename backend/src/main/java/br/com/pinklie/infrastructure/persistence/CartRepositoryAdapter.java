package br.com.pinklie.infrastructure.persistence;

import br.com.pinklie.application.exception.CartItemNotFoundException;
import br.com.pinklie.domain.model.Cart;
import br.com.pinklie.domain.model.CartItem;
import br.com.pinklie.domain.repository.CartRepository;
import br.com.pinklie.domain.repository.VariantOfferRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.Optional;
import java.util.UUID;

@Component
public class CartRepositoryAdapter implements CartRepository {

    private final SpringDataCartRepository cartRepository;
    private final VariantOfferRepository variantOfferRepository;

    public CartRepositoryAdapter(
            SpringDataCartRepository cartRepository,
            VariantOfferRepository variantOfferRepository
    ) {
        this.cartRepository = cartRepository;
        this.variantOfferRepository = variantOfferRepository;
    }

    @Override
    @Transactional
    public Cart getOrCreateAnonymous(String anonymousToken) {
        CartEntity entity = cartRepository.findDetailedByAnonymousToken(anonymousToken)
                .orElseGet(() -> cartRepository.save(CartEntity.anonymous(anonymousToken)));
        return toDomain(reload(entity.getId()));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Cart> findByUserId(UUID userId) {
        return cartRepository.findDetailedByUserId(userId).map(this::toDomain);
    }

    @Override
    @Transactional
    public Cart getOrCreateForUser(UUID userId) {
        CartEntity entity = cartRepository.findDetailedByUserId(userId)
                .orElseGet(() -> cartRepository.save(CartEntity.forUser(userId)));
        return toDomain(reload(entity.getId()));
    }

    @Override
    @Transactional
    public Cart saveItem(UUID cartId, UUID variantId, int quantity) {
        CartEntity cart = reload(cartId);
        CartItemEntity existing = cart.getItems().stream()
                .filter(item -> item.getVariantId().equals(variantId))
                .findFirst()
                .orElse(null);
        if (existing == null) {
            cart.getItems().add(CartItemEntity.create(cart, variantId, quantity));
        } else {
            existing.setQuantity(quantity);
        }
        cart.touch();
        cartRepository.save(cart);
        return toDomain(reload(cartId));
    }

    @Override
    @Transactional
    public Cart updateItemQuantity(UUID cartId, UUID itemId, int quantity) {
        CartEntity cart = reload(cartId);
        CartItemEntity item = cart.getItems().stream()
                .filter(cartItem -> cartItem.getId().equals(itemId))
                .findFirst()
                .orElseThrow(CartItemNotFoundException::new);
        item.setQuantity(quantity);
        cart.touch();
        cartRepository.save(cart);
        return toDomain(reload(cartId));
    }

    @Override
    @Transactional
    public Cart removeItem(UUID cartId, UUID itemId) {
        CartEntity cart = reload(cartId);
        boolean removed = cart.getItems().removeIf(item -> item.getId().equals(itemId));
        if (!removed) {
            throw new CartItemNotFoundException();
        }
        cart.touch();
        cartRepository.save(cart);
        return toDomain(reload(cartId));
    }

    @Override
    @Transactional
    public Cart mergeAnonymousIntoUser(String anonymousToken, UUID userId) {
        CartEntity userCart = cartRepository.findDetailedByUserId(userId)
                .orElseGet(() -> cartRepository.save(CartEntity.forUser(userId)));
        Optional<CartEntity> anonymousCart = cartRepository.findDetailedByAnonymousToken(anonymousToken);
        if (anonymousCart.isEmpty()) {
            return toDomain(reload(userCart.getId()));
        }
        CartEntity source = anonymousCart.get();
        for (CartItemEntity sourceItem : source.getItems()) {
            int stock = variantOfferRepository.findByVariantId(sourceItem.getVariantId())
                    .map(offer -> offer.stock())
                    .orElse(0);
            CartItemEntity target = userCart.getItems().stream()
                    .filter(item -> item.getVariantId().equals(sourceItem.getVariantId()))
                    .findFirst()
                    .orElse(null);
            int mergedQuantity = Math.min(
                    stock,
                    sourceItem.getQuantity() + (target == null ? 0 : target.getQuantity())
            );
            if (mergedQuantity <= 0) {
                continue;
            }
            if (target == null) {
                userCart.getItems().add(CartItemEntity.create(userCart, sourceItem.getVariantId(), mergedQuantity));
            } else {
                target.setQuantity(mergedQuantity);
            }
        }
        userCart.touch();
        cartRepository.save(userCart);
        cartRepository.delete(source);
        return toDomain(reload(userCart.getId()));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Cart> findById(UUID cartId) {
        return cartRepository.findDetailedById(cartId).map(this::toDomain);
    }

    @Override
    @Transactional
    public Cart clearItems(UUID cartId) {
        CartEntity cart = reload(cartId);
        cart.getItems().clear();
        cart.touch();
        cartRepository.save(cart);
        return toDomain(reload(cartId));
    }

    private CartEntity reload(UUID cartId) {
        return cartRepository.findDetailedById(cartId).orElseThrow();
    }

    private Cart toDomain(CartEntity entity) {
        var items = entity.getItems().stream()
                .map(item -> variantOfferRepository.findByVariantId(item.getVariantId())
                        .map(offer -> new CartItem(
                                item.getId(),
                                item.getVariantId(),
                                offer.productName(),
                                offer.slug(),
                                offer.color(),
                                offer.size(),
                                item.getQuantity(),
                                offer.wholesalePrice(),
                                offer.stock()
                        ))
                        .orElse(null))
                .filter(item -> item != null)
                .sorted(Comparator.comparing(CartItem::productName).thenComparing(CartItem::color).thenComparing(CartItem::size))
                .toList();
        return new Cart(entity.getId(), entity.getUserId(), entity.getAnonymousToken(), items);
    }
}
