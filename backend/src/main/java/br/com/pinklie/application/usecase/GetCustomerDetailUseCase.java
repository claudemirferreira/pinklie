package br.com.pinklie.application.usecase;

import br.com.pinklie.application.dto.CustomerDetailResponse;
import br.com.pinklie.application.exception.CustomerNotFoundException;
import br.com.pinklie.domain.model.Customer;
import br.com.pinklie.domain.repository.AddressRepository;
import br.com.pinklie.domain.repository.OrderRepository;
import br.com.pinklie.domain.repository.UserRepository;

import java.util.UUID;

public class GetCustomerDetailUseCase {

    private final UserRepository userRepository;
    private final AddressRepository addressRepository;
    private final OrderRepository orderRepository;

    public GetCustomerDetailUseCase(
            UserRepository userRepository,
            AddressRepository addressRepository,
            OrderRepository orderRepository
    ) {
        this.userRepository = userRepository;
        this.addressRepository = addressRepository;
        this.orderRepository = orderRepository;
    }

    public CustomerDetailResponse execute(UUID id) {
        Customer customer = userRepository.findById(id)
                .filter(found -> "CUSTOMER".equals(found.role()))
                .orElseThrow(CustomerNotFoundException::new);
        return new CustomerDetailResponse(
                customer.id(),
                customer.name(),
                customer.email(),
                customer.whatsapp(),
                customer.documentType(),
                customer.document(),
                addressRepository.findByUserId(id).stream()
                        .map(address -> new CustomerDetailResponse.Address(
                                address.id(),
                                address.cep(),
                                address.street(),
                                address.number(),
                                address.neighborhood(),
                                address.city(),
                                address.state()
                        ))
                        .toList(),
                orderRepository.findCustomerOrders(id).stream()
                        .map(order -> new CustomerDetailResponse.Order(
                                order.orderNumber(),
                                order.status(),
                                order.channel(),
                                order.total(),
                                order.createdAt()
                        ))
                        .toList()
        );
    }
}
