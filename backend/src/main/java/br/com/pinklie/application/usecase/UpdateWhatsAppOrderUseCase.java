package br.com.pinklie.application.usecase;

import br.com.pinklie.application.dto.AdminOrderResponse;
import br.com.pinklie.application.dto.UpdateAdminOrderRequest;
import br.com.pinklie.application.exception.InvalidOrderException;
import br.com.pinklie.domain.repository.OrderRepository;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public class UpdateWhatsAppOrderUseCase {

    private static final Set<String> METHODS = Set.of("PIX", "CARD", "BOLETO");

    private final OrderRepository orderRepository;

    public UpdateWhatsAppOrderUseCase(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public AdminOrderResponse execute(UUID id, UpdateAdminOrderRequest request) {
        String method = request.paymentMethod();
        if (method != null && !method.isBlank() && !METHODS.contains(method.trim().toUpperCase())) {
            throw new InvalidOrderException("Meio de pagamento inválido");
        }
        Integer shippingCents = request.shipping() == null ? null : request.shipping().movePointRight(2).intValueExact();
        List<OrderRepository.ItemQuantity> items = request.items() == null
                ? null
                : request.items().stream()
                .map(item -> new OrderRepository.ItemQuantity(item.id(), item.quantity()))
                .toList();
        return GetAdminOrderUseCase.toResponse(orderRepository.updateWhatsAppOrder(id, shippingCents, method, items));
    }
}
