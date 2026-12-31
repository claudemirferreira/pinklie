package br.com.pinklie.api;

import br.com.pinklie.application.dto.ShippingQuoteRequest;
import br.com.pinklie.application.dto.ShippingQuoteResponse;
import br.com.pinklie.application.usecase.QuoteManausShippingUseCase;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/shipping")
public class ShippingController {

    private final QuoteManausShippingUseCase quoteManausShippingUseCase;

    public ShippingController(QuoteManausShippingUseCase quoteManausShippingUseCase) {
        this.quoteManausShippingUseCase = quoteManausShippingUseCase;
    }

    @PostMapping("/quote")
    public ShippingQuoteResponse quote(@RequestBody ShippingQuoteRequest request) {
        return quoteManausShippingUseCase.execute(request);
    }
}
