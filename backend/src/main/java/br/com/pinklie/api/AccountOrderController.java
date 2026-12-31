package br.com.pinklie.api;

import br.com.pinklie.application.dto.AccountOrderDetailResponse;
import br.com.pinklie.application.dto.AccountOrderSummaryResponse;
import br.com.pinklie.application.usecase.GetMyOrderUseCase;
import br.com.pinklie.application.usecase.ListMyOrdersUseCase;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/account/orders")
public class AccountOrderController {

    private final ListMyOrdersUseCase listMyOrdersUseCase;
    private final GetMyOrderUseCase getMyOrderUseCase;

    public AccountOrderController(
            ListMyOrdersUseCase listMyOrdersUseCase,
            GetMyOrderUseCase getMyOrderUseCase
    ) {
        this.listMyOrdersUseCase = listMyOrdersUseCase;
        this.getMyOrderUseCase = getMyOrderUseCase;
    }

    @GetMapping
    public List<AccountOrderSummaryResponse> list(Authentication authentication) {
        return listMyOrdersUseCase.execute((UUID) authentication.getPrincipal());
    }

    @GetMapping("/{orderNumber}")
    public AccountOrderDetailResponse get(@PathVariable String orderNumber, Authentication authentication) {
        return getMyOrderUseCase.execute((UUID) authentication.getPrincipal(), orderNumber);
    }
}
