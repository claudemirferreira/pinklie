package br.com.pinklie.application.usecase;

import br.com.pinklie.domain.model.Payment;
import br.com.pinklie.domain.model.StoreOrder;
import br.com.pinklie.domain.repository.OrderRepository;
import br.com.pinklie.domain.repository.PaymentRepository;
import br.com.pinklie.domain.repository.StoreSettingsRepository;

import java.time.OffsetDateTime;

public class ExpireUnpaidOrdersUseCase {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final StoreSettingsRepository storeSettingsRepository;

    public ExpireUnpaidOrdersUseCase(
            OrderRepository orderRepository,
            PaymentRepository paymentRepository,
            StoreSettingsRepository storeSettingsRepository
    ) {
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
        this.storeSettingsRepository = storeSettingsRepository;
    }

    public int execute() {
        OffsetDateTime now = OffsetDateTime.now();
        int cancelled = 0;
        for (StoreOrder order : orderRepository.findAwaitingPayment()) {
            Payment payment = paymentRepository.findLatestByOrderId(order.id()).orElse(null);
            OffsetDateTime start = order.awaitingPaymentAt() == null ? order.createdAt() : order.awaitingPaymentAt();
            OffsetDateTime deadline = payment != null && payment.expiresAt() != null
                    ? payment.expiresAt()
                    : start.plusMinutes(storeSettingsRepository.pixExpiresMinutes());
            if (deadline.isAfter(now)) {
                continue;
            }
            if (orderRepository.cancelAndRestoreStock(order.id())) {
                if (payment != null && !"APPROVED".equals(payment.status())) {
                    paymentRepository.save(new Payment(
                            payment.id(),
                            payment.orderId(),
                            payment.method(),
                            "EXPIRED",
                            payment.externalId(),
                            payment.qrCode(),
                            payment.qrCodeBase64(),
                            payment.digitableLine(),
                            payment.expiresAt(),
                            payment.payload()
                    ));
                }
                cancelled++;
            }
        }
        return cancelled;
    }
}
