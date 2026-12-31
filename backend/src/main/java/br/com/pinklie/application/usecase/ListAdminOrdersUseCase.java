package br.com.pinklie.application.usecase;

import br.com.pinklie.application.dto.AdminOrderResponse;
import br.com.pinklie.domain.model.Payment;
import br.com.pinklie.domain.repository.OrderRepository;
import br.com.pinklie.domain.repository.PaymentRepository;

import java.util.List;

public class ListAdminOrdersUseCase {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;

    public ListAdminOrdersUseCase(OrderRepository orderRepository, PaymentRepository paymentRepository) {
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
    }

    public List<AdminOrderResponse> execute(String status, String channel, String payment) {
        String paymentFilter = payment == null || payment.isBlank() ? null : payment.trim().toUpperCase();
        return orderRepository.findAdminOrders(status, channel).stream()
                .filter(order -> paymentFilter == null || paymentFilter.equals(paymentStatus(order.id())))
                .map(GetAdminOrderUseCase::toResponse)
                .toList();
    }

    private String paymentStatus(java.util.UUID orderId) {
        return paymentRepository.findLatestByOrderId(orderId).map(Payment::status).orElse("");
    }
}
