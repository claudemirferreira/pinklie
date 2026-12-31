package br.com.pinklie.application.usecase;

import br.com.pinklie.application.dto.CustomerSummaryResponse;
import br.com.pinklie.domain.repository.UserRepository;

import java.util.List;

public class SearchCustomersUseCase {

    private final UserRepository userRepository;

    public SearchCustomersUseCase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<CustomerSummaryResponse> execute(String query) {
        return userRepository.searchCustomers(query).stream()
                .map(customer -> new CustomerSummaryResponse(
                        customer.id(),
                        customer.name(),
                        customer.email(),
                        customer.whatsapp(),
                        customer.documentType(),
                        customer.document()
                ))
                .toList();
    }
}
