package br.com.pinklie.application.usecase;

import br.com.pinklie.application.dto.AdminOrderResponse;
import br.com.pinklie.application.exception.InvalidOrderException;
import br.com.pinklie.application.exception.OrderNotFoundException;
import br.com.pinklie.domain.model.AdminOrder;
import br.com.pinklie.domain.policy.OrderStatusTransitionPolicy;
import br.com.pinklie.domain.repository.OrderRepository;

import java.util.Locale;
import java.util.UUID;

public class ChangeOrderStatusUseCase {

    private final OrderRepository orderRepository;
    private final OrderStatusTransitionPolicy policy = new OrderStatusTransitionPolicy();

    public ChangeOrderStatusUseCase(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public AdminOrderResponse execute(UUID id, String status) {
        if (status == null || status.isBlank()) {
            throw new InvalidOrderException("Informe o status");
        }
        String target = status.trim().toUpperCase(Locale.ROOT);
        AdminOrder order = orderRepository.findAdminById(id).orElseThrow(OrderNotFoundException::new);
        if (!policy.allowed(order.status(), target)) {
            throw new InvalidOrderException("Transição de status inválida");
        }
        return GetAdminOrderUseCase.toResponse(
                orderRepository.changeStatus(id, target, policy.restoresStock(order.status(), target))
        );
    }
}
