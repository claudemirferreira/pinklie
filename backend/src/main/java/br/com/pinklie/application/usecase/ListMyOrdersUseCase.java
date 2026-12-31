package br.com.pinklie.application.usecase;

import br.com.pinklie.application.dto.AccountOrderSummaryResponse;
import br.com.pinklie.domain.repository.OrderRepository;

import java.util.List;
import java.util.UUID;

public class ListMyOrdersUseCase {

    private final OrderRepository orderRepository;

    public ListMyOrdersUseCase(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public List<AccountOrderSummaryResponse> execute(UUID userId) {
        return orderRepository.findCustomerOrders(userId).stream()
                .map(order -> new AccountOrderSummaryResponse(
                        order.orderNumber(),
                        order.status(),
                        order.channel(),
                        order.total(),
                        order.createdAt()
                ))
                .toList();
    }
}
