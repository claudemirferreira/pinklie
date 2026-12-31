package br.com.pinklie.application.usecase;

import br.com.pinklie.application.dto.AccountOrderDetailResponse;
import br.com.pinklie.application.exception.OrderNotFoundException;
import br.com.pinklie.domain.model.AdminOrder;
import br.com.pinklie.domain.model.Payment;
import br.com.pinklie.domain.repository.OrderRepository;
import br.com.pinklie.domain.repository.PaymentRepository;

import java.util.UUID;

public class GetMyOrderUseCase {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;

    public GetMyOrderUseCase(OrderRepository orderRepository, PaymentRepository paymentRepository) {
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
    }

    public AccountOrderDetailResponse execute(UUID userId, String orderNumber) {
        AdminOrder order = orderRepository.findCustomerOrder(orderNumber, userId)
                .orElseThrow(OrderNotFoundException::new);
        Payment payment = paymentRepository.findLatestByOrderId(order.id()).orElse(null);
        String paymentMethod = payment != null ? payment.method() : order.paymentMethod();
        String paymentStatus = payment != null ? payment.status() : paymentStatusFromOrder(order.status());
        return new AccountOrderDetailResponse(
                order.orderNumber(),
                order.status(),
                order.channel(),
                order.subtotal(),
                order.shipping(),
                order.total(),
                paymentMethod,
                paymentStatus,
                order.cep(),
                order.street(),
                order.number(),
                order.neighborhood(),
                order.city(),
                order.state(),
                order.createdAt(),
                order.items().stream()
                        .map(item -> new AccountOrderDetailResponse.Item(
                                item.productName(),
                                item.color(),
                                item.size(),
                                item.quantity(),
                                item.unitPrice()
                        ))
                        .toList()
        );
    }

    private String paymentStatusFromOrder(String status) {
        return "PAID".equals(status) ? "APPROVED" : null;
    }
}
