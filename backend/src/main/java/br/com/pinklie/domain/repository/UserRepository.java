package br.com.pinklie.domain.repository;

import br.com.pinklie.domain.model.Customer;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository {

    Customer save(Customer customer);

    Optional<Customer> findByEmail(String email);

    Optional<Customer> findByDocument(String document);

    Optional<Customer> findById(UUID id);

    java.util.List<Customer> searchCustomers(String query);
}
