package br.com.pinklie.application.usecase;

import br.com.pinklie.application.dto.CheckoutResponse;
import br.com.pinklie.application.exception.AddressNotFoundException;
import br.com.pinklie.application.exception.EmptyCartException;
import br.com.pinklie.application.exception.InsufficientStockException;
import br.com.pinklie.domain.model.Address;
import br.com.pinklie.domain.model.Cart;
import br.com.pinklie.domain.model.CartIdentity;
import br.com.pinklie.domain.model.CartItem;
import br.com.pinklie.domain.model.PlacedOrder;
import br.com.pinklie.domain.policy.MinOrderPolicy;
import br.com.pinklie.domain.repository.AddressRepository;
import br.com.pinklie.domain.repository.CartRepository;
import br.com.pinklie.domain.repository.OrderRepository;
import br.com.pinklie.domain.repository.StoreSettingsRepository;

import java.util.UUID;

public class PlaceOrderUseCase {

    private final CartRepository cartRepository;
    private final AddressRepository addressRepository;
    private final OrderRepository orderRepository;
    private final StoreSettingsRepository storeSettingsRepository;
    private final ValidateManausAddressUseCase validateManausAddressUseCase;
    private final MinOrderPolicy minOrderPolicy = new MinOrderPolicy();

    public PlaceOrderUseCase(
            CartRepository cartRepository,
            AddressRepository addressRepository,
            OrderRepository orderRepository,
            StoreSettingsRepository storeSettingsRepository,
            ValidateManausAddressUseCase validateManausAddressUseCase
    ) {
        this.cartRepository = cartRepository;
        this.addressRepository = addressRepository;
        this.orderRepository = orderRepository;
        this.storeSettingsRepository = storeSettingsRepository;
        this.validateManausAddressUseCase = validateManausAddressUseCase;
    }

    public CheckoutResponse execute(UUID userId, CartIdentity identity, UUID addressId) {
        Address address = addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(AddressNotFoundException::new);
        validateManausAddressUseCase.execute(address.cep(), address.city(), address.state());
        Cart cart = CartLocator.resolve(cartRepository, identity);
        if (cart.items().isEmpty()) {
            throw new EmptyCartException();
        }
        var min = minOrderPolicy.evaluate(cart.subtotal(), storeSettingsRepository.minOrderCents());
        if (!min.minOrderReached()) {
            throw new br.com.pinklie.application.exception.MinOrderNotReachedException(min.missingToMinOrder());
        }
        for (CartItem item : cart.items()) {
            if (item.quantity() > item.stock()) {
                throw new InsufficientStockException(item.stock());
            }
        }
        PlacedOrder order = orderRepository.placeSiteOrder(
                cart,
                address,
                storeSettingsRepository.manausShippingCents(),
                storeSettingsRepository.manausDeadlineDays()
        );
        return new CheckoutResponse(
                order.orderNumber(),
                order.status(),
                order.subtotal(),
                order.shipping(),
                order.total()
        );
    }
}
