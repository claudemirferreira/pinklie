package br.com.pinklie.api;

import br.com.pinklie.application.usecase.AssertMinOrderUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class MinOrderController {

    private final AssertMinOrderUseCase assertMinOrderUseCase;

    public MinOrderController(AssertMinOrderUseCase assertMinOrderUseCase) {
        this.assertMinOrderUseCase = assertMinOrderUseCase;
    }

    @PostMapping("/api/checkout")
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public void checkout(@RequestHeader("X-Cart-Token") String cartToken) {
        assertMinOrderUseCase.execute(cartToken);
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Login necessário para fechar o pedido no site");
    }

    @PostMapping("/api/orders/whatsapp")
    @ResponseStatus(HttpStatus.NOT_IMPLEMENTED)
    public void whatsapp(@RequestHeader("X-Cart-Token") String cartToken) {
        assertMinOrderUseCase.execute(cartToken);
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "Pedido pelo WhatsApp entra na HU-11");
    }
}
