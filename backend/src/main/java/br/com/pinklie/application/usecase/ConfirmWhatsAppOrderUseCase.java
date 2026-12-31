package br.com.pinklie.application.usecase;

import br.com.pinklie.application.dto.AdminOrderResponse;
import br.com.pinklie.application.dto.ConfirmWhatsAppOrderRequest;
import br.com.pinklie.domain.repository.OrderRepository;

import java.util.UUID;

public class ConfirmWhatsAppOrderUseCase {

    private final OrderRepository orderRepository;

    public ConfirmWhatsAppOrderUseCase(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public AdminOrderResponse execute(UUID id, ConfirmWhatsAppOrderRequest request) {
        Integer shippingCents = request.shipping() == null ? null : request.shipping().movePointRight(2).intValueExact();
        return GetAdminOrderUseCase.toResponse(
                orderRepository.confirmWhatsAppOrder(id, request.paymentAlreadyReceived(), shippingCents)
        );
    }
}
