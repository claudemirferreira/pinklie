package br.com.pinklie.application.usecase;

import br.com.pinklie.application.dto.CreatePaymentRequest;
import br.com.pinklie.application.dto.PaymentResponse;
import br.com.pinklie.application.exception.InvalidPaymentException;
import br.com.pinklie.application.exception.OrderNotFoundException;
import br.com.pinklie.application.exception.PaymentMethodDisabledException;
import br.com.pinklie.domain.model.Customer;
import br.com.pinklie.domain.model.Payment;
import br.com.pinklie.domain.model.StoreOrder;
import br.com.pinklie.domain.payment.GatewayCharge;
import br.com.pinklie.domain.payment.GatewayChargeRequest;
import br.com.pinklie.domain.payment.PaymentGateway;
import br.com.pinklie.domain.repository.OrderRepository;
import br.com.pinklie.domain.repository.PaymentRepository;
import br.com.pinklie.domain.repository.StoreSettingsRepository;
import br.com.pinklie.domain.repository.UserRepository;

import java.time.OffsetDateTime;
import java.util.Set;
import java.util.UUID;

public class CreatePaymentUseCase {

    private static final Set<String> METHODS = Set.of("PIX", "CARD", "BOLETO");

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final UserRepository userRepository;
    private final StoreSettingsRepository storeSettingsRepository;
    private final PaymentGateway paymentGateway;

    public CreatePaymentUseCase(
            OrderRepository orderRepository,
            PaymentRepository paymentRepository,
            UserRepository userRepository,
            StoreSettingsRepository storeSettingsRepository,
            PaymentGateway paymentGateway
    ) {
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
        this.userRepository = userRepository;
        this.storeSettingsRepository = storeSettingsRepository;
        this.paymentGateway = paymentGateway;
    }

    public PaymentResponse execute(UUID userId, CreatePaymentRequest request) {
        String method = request.method().trim().toUpperCase();
        if (!METHODS.contains(method)) {
            throw new InvalidPaymentException("Meio de pagamento inválido");
        }
        if (!enabled(method)) {
            throw new PaymentMethodDisabledException();
        }
        if ("CARD".equals(method) && (request.cardToken() == null || request.cardToken().isBlank())) {
            throw new InvalidPaymentException("Token do cartão é obrigatório");
        }
        StoreOrder order = orderRepository.findByOrderNumberAndUserId(request.orderNumber(), userId)
                .orElseThrow(OrderNotFoundException::new);
        if (!"AWAITING_PAYMENT".equals(order.status())) {
            throw new InvalidPaymentException("Pedido não está aguardando pagamento");
        }
        Customer customer = userRepository.findById(userId).orElseThrow(OrderNotFoundException::new);
        OffsetDateTime expiresAt = expiresAt(method);
        GatewayCharge charge = paymentGateway.create(new GatewayChargeRequest(
                method,
                order.total(),
                order.orderNumber(),
                customer.email(),
                customer.name(),
                customer.documentType(),
                customer.document(),
                order.cep(),
                order.street(),
                order.number(),
                order.neighborhood(),
                order.city(),
                order.state(),
                request.cardToken(),
                request.paymentMethodId(),
                request.installments(),
                expiresAt
        ));
        Payment payment = paymentRepository.save(new Payment(
                UUID.randomUUID(),
                order.id(),
                method,
                charge.status(),
                charge.externalId(),
                charge.qrCode(),
                charge.qrCodeBase64(),
                charge.digitableLine(),
                charge.expiresAt() == null ? expiresAt : charge.expiresAt(),
                charge.payload()
        ));
        String orderStatus = order.status();
        if ("APPROVED".equals(charge.status())) {
            orderRepository.markPaid(order.id());
            orderStatus = "PAID";
        }
        return GetOrderPaymentUseCase.toResponse(payment, orderStatus);
    }

    private boolean enabled(String method) {
        return switch (method) {
            case "PIX" -> storeSettingsRepository.pixEnabled();
            case "CARD" -> storeSettingsRepository.cardEnabled();
            case "BOLETO" -> storeSettingsRepository.boletoEnabled();
            default -> false;
        };
    }

    private OffsetDateTime expiresAt(String method) {
        OffsetDateTime now = OffsetDateTime.now();
        return switch (method) {
            case "PIX" -> now.plusMinutes(storeSettingsRepository.pixExpiresMinutes());
            case "BOLETO" -> now.plusDays(storeSettingsRepository.boletoDueDays());
            default -> now.plusMinutes(storeSettingsRepository.pixExpiresMinutes());
        };
    }
}
