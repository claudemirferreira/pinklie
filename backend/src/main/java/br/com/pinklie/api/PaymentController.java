package br.com.pinklie.api;

import br.com.pinklie.application.dto.CreatePaymentRequest;
import br.com.pinklie.application.dto.OrderPaymentView;
import br.com.pinklie.application.dto.PaymentResponse;
import br.com.pinklie.application.usecase.CreatePaymentUseCase;
import br.com.pinklie.application.usecase.GetOrderPaymentUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
public class PaymentController {

    private final CreatePaymentUseCase createPaymentUseCase;
    private final GetOrderPaymentUseCase getOrderPaymentUseCase;

    public PaymentController(
            CreatePaymentUseCase createPaymentUseCase,
            GetOrderPaymentUseCase getOrderPaymentUseCase
    ) {
        this.createPaymentUseCase = createPaymentUseCase;
        this.getOrderPaymentUseCase = getOrderPaymentUseCase;
    }

    @PostMapping("/api/payments")
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponse create(@Valid @RequestBody CreatePaymentRequest request, Authentication authentication) {
        return createPaymentUseCase.execute((UUID) authentication.getPrincipal(), request);
    }

    @GetMapping("/api/orders/{orderNumber}")
    public OrderPaymentView order(@PathVariable String orderNumber, Authentication authentication) {
        return getOrderPaymentUseCase.execute((UUID) authentication.getPrincipal(), orderNumber);
    }
}
