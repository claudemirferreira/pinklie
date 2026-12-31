package br.com.pinklie.api;

import br.com.pinklie.application.dto.WhatsAppOrderRequest;
import br.com.pinklie.application.dto.WhatsAppOrderResponse;
import br.com.pinklie.application.usecase.CreateWhatsAppOrderUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WhatsAppOrderController {

    private final CreateWhatsAppOrderUseCase createWhatsAppOrderUseCase;

    public WhatsAppOrderController(CreateWhatsAppOrderUseCase createWhatsAppOrderUseCase) {
        this.createWhatsAppOrderUseCase = createWhatsAppOrderUseCase;
    }

    @PostMapping("/api/orders/whatsapp")
    @ResponseStatus(HttpStatus.CREATED)
    public WhatsAppOrderResponse create(
            @RequestBody(required = false) WhatsAppOrderRequest request,
            @RequestHeader(value = "X-Cart-Token", required = false) String cartToken
    ) {
        return createWhatsAppOrderUseCase.execute(CurrentCart.identity(cartToken), request);
    }
}
