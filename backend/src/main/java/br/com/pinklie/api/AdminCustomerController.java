package br.com.pinklie.api;

import br.com.pinklie.application.dto.CustomerDetailResponse;
import br.com.pinklie.application.dto.CustomerSummaryResponse;
import br.com.pinklie.application.usecase.GetCustomerDetailUseCase;
import br.com.pinklie.application.usecase.SearchCustomersUseCase;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/customers")
public class AdminCustomerController {

    private final SearchCustomersUseCase searchCustomersUseCase;
    private final GetCustomerDetailUseCase getCustomerDetailUseCase;

    public AdminCustomerController(
            SearchCustomersUseCase searchCustomersUseCase,
            GetCustomerDetailUseCase getCustomerDetailUseCase
    ) {
        this.searchCustomersUseCase = searchCustomersUseCase;
        this.getCustomerDetailUseCase = getCustomerDetailUseCase;
    }

    @GetMapping
    public List<CustomerSummaryResponse> search(@RequestParam(required = false) String q) {
        return searchCustomersUseCase.execute(q);
    }

    @GetMapping("/{id}")
    public CustomerDetailResponse get(@PathVariable UUID id) {
        return getCustomerDetailUseCase.execute(id);
    }
}
