package br.com.pinklie.application.usecase;

import br.com.pinklie.application.dto.AdminOrderResponse;
import br.com.pinklie.application.exception.InvalidOrderException;
import br.com.pinklie.application.exception.OrderNotFoundException;
import br.com.pinklie.domain.repository.OrderRepository;

import java.util.UUID;

public class CancelOrderUseCase {

    private final OrderRepository orderRepository;

    public CancelOrderUseCase(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public AdminOrderResponse execute(UUID id) {
        if (!orderRepository.cancelWhatsAppOrder(id)) {
            orderRepository.findAdminById(id).orElseThrow(OrderNotFoundException::new);
            throw new InvalidOrderException("Pedido não pode ser cancelado neste status");
        }
        return GetAdminOrderUseCase.toResponse(orderRepository.findAdminById(id).orElseThrow(OrderNotFoundException::new));
    }
}
