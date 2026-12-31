package br.com.pinklie.api;

import br.com.pinklie.application.dto.CheckoutRequest;
import br.com.pinklie.application.dto.CheckoutResponse;
import br.com.pinklie.application.usecase.PlaceOrderUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
public class CheckoutController {

    private final PlaceOrderUseCase placeOrderUseCase;

    public CheckoutController(PlaceOrderUseCase placeOrderUseCase) {
        this.placeOrderUseCase = placeOrderUseCase;
    }

    @PostMapping("/api/checkout")
    @ResponseStatus(HttpStatus.CREATED)
    public CheckoutResponse checkout(
            @Valid @RequestBody CheckoutRequest request,
            @RequestHeader(value = "X-Cart-Token", required = false) String cartToken,
            Authentication authentication
    ) {
        return placeOrderUseCase.execute(
                (UUID) authentication.getPrincipal(),
                CurrentCart.identity(cartToken),
                request.addressId()
        );
    }
}
