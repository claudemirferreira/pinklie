package br.com.pinklie.api;

import br.com.pinklie.application.dto.AdminOrderResponse;
import br.com.pinklie.application.dto.ChangeOrderStatusRequest;
import br.com.pinklie.application.dto.ConfirmWhatsAppOrderRequest;
import br.com.pinklie.application.dto.UpdateAdminOrderRequest;
import br.com.pinklie.application.usecase.CancelOrderUseCase;
import br.com.pinklie.application.usecase.ChangeOrderStatusUseCase;
import br.com.pinklie.application.usecase.ConfirmWhatsAppOrderUseCase;
import br.com.pinklie.application.usecase.GetAdminOrderUseCase;
import br.com.pinklie.application.usecase.ListAdminOrdersUseCase;
import br.com.pinklie.application.usecase.UpdateWhatsAppOrderUseCase;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/orders")
public class AdminOrderController {

    private final GetAdminOrderUseCase getAdminOrderUseCase;
    private final ListAdminOrdersUseCase listAdminOrdersUseCase;
    private final UpdateWhatsAppOrderUseCase updateWhatsAppOrderUseCase;
    private final ConfirmWhatsAppOrderUseCase confirmWhatsAppOrderUseCase;
    private final CancelOrderUseCase cancelOrderUseCase;
    private final ChangeOrderStatusUseCase changeOrderStatusUseCase;

    public AdminOrderController(
            GetAdminOrderUseCase getAdminOrderUseCase,
            ListAdminOrdersUseCase listAdminOrdersUseCase,
            UpdateWhatsAppOrderUseCase updateWhatsAppOrderUseCase,
            ConfirmWhatsAppOrderUseCase confirmWhatsAppOrderUseCase,
            CancelOrderUseCase cancelOrderUseCase,
            ChangeOrderStatusUseCase changeOrderStatusUseCase
    ) {
        this.getAdminOrderUseCase = getAdminOrderUseCase;
        this.listAdminOrdersUseCase = listAdminOrdersUseCase;
        this.updateWhatsAppOrderUseCase = updateWhatsAppOrderUseCase;
        this.confirmWhatsAppOrderUseCase = confirmWhatsAppOrderUseCase;
        this.cancelOrderUseCase = cancelOrderUseCase;
        this.changeOrderStatusUseCase = changeOrderStatusUseCase;
    }

    @GetMapping
    public List<AdminOrderResponse> list(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String channel,
            @RequestParam(required = false) String payment
    ) {
        return listAdminOrdersUseCase.execute(status, channel, payment);
    }

    @GetMapping("/{id}")
    public AdminOrderResponse get(@PathVariable UUID id) {
        return getAdminOrderUseCase.execute(id);
    }

    @PatchMapping("/{id}")
    public AdminOrderResponse update(@PathVariable UUID id, @RequestBody UpdateAdminOrderRequest request) {
        return updateWhatsAppOrderUseCase.execute(id, request);
    }

    @PostMapping("/{id}/confirm")
    public AdminOrderResponse confirm(@PathVariable UUID id, @RequestBody ConfirmWhatsAppOrderRequest request) {
        return confirmWhatsAppOrderUseCase.execute(id, request);
    }

    @PostMapping("/{id}/cancel")
    public AdminOrderResponse cancel(@PathVariable UUID id) {
        return cancelOrderUseCase.execute(id);
    }

    @PatchMapping("/{id}/status")
    public AdminOrderResponse status(@PathVariable UUID id, @RequestBody ChangeOrderStatusRequest request) {
        return changeOrderStatusUseCase.execute(id, request.status());
    }
}
