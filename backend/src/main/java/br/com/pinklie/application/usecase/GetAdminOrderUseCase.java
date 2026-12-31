package br.com.pinklie.application.usecase;

import br.com.pinklie.application.dto.AdminOrderResponse;
import br.com.pinklie.application.exception.OrderNotFoundException;
import br.com.pinklie.domain.model.AdminOrder;
import br.com.pinklie.domain.repository.OrderRepository;

import java.util.List;
import java.util.UUID;

public class GetAdminOrderUseCase {

    private final OrderRepository orderRepository;

    public GetAdminOrderUseCase(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public AdminOrderResponse execute(UUID id) {
        return toResponse(orderRepository.findAdminById(id).orElseThrow(OrderNotFoundException::new));
    }

    public List<AdminOrderResponse> list(String status, String channel) {
        return orderRepository.findAdminOrders(status, channel).stream().map(GetAdminOrderUseCase::toResponse).toList();
    }

    static AdminOrderResponse toResponse(AdminOrder order) {
        return new AdminOrderResponse(
                order.id(),
                order.orderNumber(),
                order.userId(),
                order.status(),
                order.channel(),
                order.customerName(),
                order.customerWhatsapp(),
                order.subtotal(),
                order.shipping(),
                order.total(),
                order.paymentMethod(),
                order.cep(),
                order.street(),
                order.number(),
                order.neighborhood(),
                order.city(),
                order.state(),
                order.createdAt(),
                order.items().stream()
                        .map(item -> new AdminOrderResponse.Item(
                                item.id(),
                                item.variantId(),
                                item.productName(),
                                item.color(),
                                item.size(),
                                item.quantity(),
                                item.unitPrice(),
                                item.stock()
                        ))
                        .toList()
        );
    }
}
