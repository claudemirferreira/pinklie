package br.com.pinklie.api;

import br.com.pinklie.application.usecase.AssertMinOrderUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
public class MinOrderController {

    private final AssertMinOrderUseCase assertMinOrderUseCase;

    public MinOrderController(AssertMinOrderUseCase assertMinOrderUseCase) {
        this.assertMinOrderUseCase = assertMinOrderUseCase;
    }

    @PostMapping("/api/checkout")
    public Map<String, Object> checkout(
            @RequestHeader(value = "X-Cart-Token", required = false) String cartToken
    ) {
        assertMinOrderUseCase.execute(CurrentCart.identity(cartToken));
        return Map.of("allowed", true);
    }

    @PostMapping("/api/orders/whatsapp")
    @ResponseStatus(HttpStatus.NOT_IMPLEMENTED)
    public void whatsapp(@RequestHeader(value = "X-Cart-Token", required = false) String cartToken) {
        assertMinOrderUseCase.execute(CurrentCart.identity(cartToken));
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "Pedido pelo WhatsApp entra na HU-11");
    }
}
