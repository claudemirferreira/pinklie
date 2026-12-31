package br.com.pinklie.infrastructure.persistence;

import br.com.pinklie.domain.model.Customer;
import br.com.pinklie.domain.repository.UserRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Component
public class UserRepositoryAdapter implements UserRepository {

    private final SpringDataUserRepository repository;

    public UserRepositoryAdapter(SpringDataUserRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public Customer save(Customer customer) {
        return repository.save(UserEntity.fromDomain(customer)).toDomain();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Customer> findByEmail(String email) {
        return repository.findByEmail(email).map(UserEntity::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Customer> findByDocument(String document) {
        return repository.findByDocument(document).map(UserEntity::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Customer> findById(UUID id) {
        return repository.findById(id).map(UserEntity::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public java.util.List<Customer> searchCustomers(String query) {
        String text = query == null ? "" : query.trim();
        String digits = text.replaceAll("\\D", "");
        if (digits.isBlank()) {
            digits = text;
        }
        return repository.searchCustomers(text, digits).stream().map(UserEntity::toDomain).toList();
    }
}
