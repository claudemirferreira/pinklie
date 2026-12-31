package br.com.pinklie.application.usecase;

import br.com.pinklie.application.dto.WhatsAppOrderRequest;
import br.com.pinklie.application.dto.WhatsAppOrderResponse;
import br.com.pinklie.application.exception.EmptyCartException;
import br.com.pinklie.application.exception.InsufficientStockException;
import br.com.pinklie.application.exception.InvalidOrderException;
import br.com.pinklie.application.exception.MinOrderNotReachedException;
import br.com.pinklie.application.exception.WhatsAppNotConfiguredException;
import br.com.pinklie.application.service.WhatsAppMessageFormatter;
import br.com.pinklie.domain.model.AdminOrder;
import br.com.pinklie.domain.model.Cart;
import br.com.pinklie.domain.model.CartIdentity;
import br.com.pinklie.domain.model.CartItem;
import br.com.pinklie.domain.model.Customer;
import br.com.pinklie.domain.model.WhatsAppOrderDraft;
import br.com.pinklie.domain.policy.MinOrderPolicy;
import br.com.pinklie.domain.repository.CartRepository;
import br.com.pinklie.domain.repository.OrderRepository;
import br.com.pinklie.domain.repository.StoreSettingsRepository;
import br.com.pinklie.domain.repository.UserRepository;

public class CreateWhatsAppOrderUseCase {

    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;
    private final StoreSettingsRepository storeSettingsRepository;
    private final UserRepository userRepository;
    private final ValidateManausAddressUseCase validateManausAddressUseCase;
    private final WhatsAppMessageFormatter formatter;
    private final MinOrderPolicy minOrderPolicy = new MinOrderPolicy();

    public CreateWhatsAppOrderUseCase(
            CartRepository cartRepository,
            OrderRepository orderRepository,
            StoreSettingsRepository storeSettingsRepository,
            UserRepository userRepository,
            ValidateManausAddressUseCase validateManausAddressUseCase,
            WhatsAppMessageFormatter formatter
    ) {
        this.cartRepository = cartRepository;
        this.orderRepository = orderRepository;
        this.storeSettingsRepository = storeSettingsRepository;
        this.userRepository = userRepository;
        this.validateManausAddressUseCase = validateManausAddressUseCase;
        this.formatter = formatter;
    }

    public WhatsAppOrderResponse execute(CartIdentity identity, WhatsAppOrderRequest request) {
        Cart cart = CartLocator.resolve(cartRepository, identity);
        var min = minOrderPolicy.evaluate(cart.subtotal(), storeSettingsRepository.minOrderCents());
        if (!min.minOrderReached()) {
            throw new MinOrderNotReachedException(min.missingToMinOrder());
        }
        if (cart.items().isEmpty()) {
            throw new EmptyCartException();
        }
        String storeNumber = storeSettingsRepository.whatsappNumber();
        if (storeNumber == null || storeNumber.isBlank()) {
            throw new WhatsAppNotConfiguredException();
        }
        for (CartItem item : cart.items()) {
            if (item.quantity() > item.stock()) {
                throw new InsufficientStockException(item.stock());
            }
        }
        Customer customer = identity.authenticated()
                ? userRepository.findById(identity.userId()).orElse(null)
                : null;
        String name = firstNonBlank(request == null ? null : request.customerName(), customer == null ? null : customer.name());
        String whatsapp = digits(firstNonBlank(request == null ? null : request.whatsapp(), customer == null ? null : customer.whatsapp()));
        if (name == null || whatsapp == null) {
            throw new InvalidOrderException("Informe nome e WhatsApp para enviar o pedido");
        }
        WhatsAppOrderRequest.Address address = request == null ? null : request.address();
        String cep = null;
        String street = null;
        String number = null;
        String neighborhood = null;
        String city = null;
        String state = null;
        if (address != null && hasAddress(address)) {
            var parsed = validateManausAddressUseCase.execute(address.cep(), address.city(), address.state());
            if (blank(address.street()) || blank(address.number()) || blank(address.resolvedNeighborhood())) {
                throw new InvalidOrderException("Endereço incompleto");
            }
            cep = parsed.value();
            street = address.street().trim();
            number = address.number().trim();
            neighborhood = address.resolvedNeighborhood().trim();
            city = address.city().trim();
            state = address.state().trim().toUpperCase();
        }
        AdminOrder order = orderRepository.placeWhatsAppOrder(
                cart,
                new WhatsAppOrderDraft(
                        identity.authenticated() ? identity.userId() : null,
                        name,
                        whatsapp,
                        cep,
                        street,
                        number,
                        neighborhood,
                        city,
                        state
                ),
                storeSettingsRepository.manausDeadlineDays()
        );
        String message = formatter.format(order);
        return new WhatsAppOrderResponse(
                order.orderNumber(),
                order.status(),
                formatter.contactUrl(storeNumber.trim(), message)
        );
    }

    private boolean hasAddress(WhatsAppOrderRequest.Address address) {
        return !blank(address.cep())
                || !blank(address.street())
                || !blank(address.number())
                || !blank(address.resolvedNeighborhood())
                || !blank(address.city())
                || !blank(address.state());
    }

    private String firstNonBlank(String first, String second) {
        if (!blank(first)) {
            return first.trim();
        }
        if (!blank(second)) {
            return second.trim();
        }
        return null;
    }

    private String digits(String value) {
        if (value == null) {
            return null;
        }
        String digits = value.replaceAll("\\D", "");
        return digits.isBlank() ? null : digits;
    }

    private boolean blank(String value) {
        return value == null || value.isBlank();
    }
}
