package br.com.pinklie.application.usecase;

import br.com.pinklie.domain.model.Payment;
import br.com.pinklie.domain.payment.GatewayPayment;
import br.com.pinklie.domain.payment.PaymentGateway;
import br.com.pinklie.domain.repository.OrderRepository;
import br.com.pinklie.domain.repository.PaymentRepository;

public class HandlePaymentWebhookUseCase {

    private final PaymentGateway paymentGateway;
    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    public HandlePaymentWebhookUseCase(
            PaymentGateway paymentGateway,
            PaymentRepository paymentRepository,
            OrderRepository orderRepository
    ) {
        this.paymentGateway = paymentGateway;
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
    }

    public void execute(String externalId) {
        if (externalId == null || externalId.isBlank()) {
            return;
        }
        Payment payment = paymentRepository.findByExternalId(externalId).orElse(null);
        if (payment == null) {
            return;
        }
        if ("APPROVED".equals(payment.status())) {
            orderRepository.markPaid(payment.orderId());
            return;
        }
        GatewayPayment remote = paymentGateway.fetch(externalId);
        Payment updated = new Payment(
                payment.id(),
                payment.orderId(),
                payment.method(),
                remote.status(),
                payment.externalId(),
                payment.qrCode(),
                payment.qrCodeBase64(),
                payment.digitableLine(),
                payment.expiresAt(),
                payment.payload()
        );
        paymentRepository.save(updated);
        if ("APPROVED".equals(remote.status())) {
            orderRepository.markPaid(payment.orderId());
        }
    }
}
