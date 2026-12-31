package br.com.pinklie.application.usecase;

import br.com.pinklie.application.dto.OrderPaymentView;
import br.com.pinklie.application.dto.PaymentResponse;
import br.com.pinklie.application.exception.OrderNotFoundException;
import br.com.pinklie.domain.model.Payment;
import br.com.pinklie.domain.model.StoreOrder;
import br.com.pinklie.domain.repository.OrderRepository;
import br.com.pinklie.domain.repository.PaymentRepository;
import br.com.pinklie.domain.repository.StoreSettingsRepository;

import java.util.UUID;

public class GetOrderPaymentUseCase {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final StoreSettingsRepository storeSettingsRepository;
    private final String publicKey;
    private final boolean sandbox;

    public GetOrderPaymentUseCase(
            OrderRepository orderRepository,
            PaymentRepository paymentRepository,
            StoreSettingsRepository storeSettingsRepository,
            String publicKey,
            boolean sandbox
    ) {
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
        this.storeSettingsRepository = storeSettingsRepository;
        this.publicKey = publicKey;
        this.sandbox = sandbox;
    }

    public OrderPaymentView execute(UUID userId, String orderNumber) {
        StoreOrder order = orderRepository.findByOrderNumberAndUserId(orderNumber, userId)
                .orElseThrow(OrderNotFoundException::new);
        Payment payment = paymentRepository.findLatestByOrderId(order.id()).orElse(null);
        return new OrderPaymentView(
                order.orderNumber(),
                order.status(),
                order.total(),
                storeSettingsRepository.pixEnabled(),
                storeSettingsRepository.cardEnabled(),
                storeSettingsRepository.boletoEnabled(),
                publicKey,
                sandbox,
                payment == null ? null : toResponse(payment, order.status())
        );
    }

    static PaymentResponse toResponse(Payment payment, String orderStatus) {
        return new PaymentResponse(
                payment.id(),
                payment.method(),
                payment.status(),
                payment.qrCode(),
                payment.qrCodeBase64(),
                payment.digitableLine(),
                payment.expiresAt(),
                orderStatus
        );
    }
}
