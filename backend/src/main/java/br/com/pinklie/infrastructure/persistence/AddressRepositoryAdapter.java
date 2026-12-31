package br.com.pinklie.infrastructure.persistence;

import br.com.pinklie.domain.model.Address;
import br.com.pinklie.domain.repository.AddressRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Component
public class AddressRepositoryAdapter implements AddressRepository {

    private final SpringDataAddressRepository repository;

    public AddressRepositoryAdapter(SpringDataAddressRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public Address save(Address address) {
        return repository.save(AddressEntity.fromDomain(address)).toDomain();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Address> findByIdAndUserId(UUID id, UUID userId) {
        return repository.findByIdAndUserId(id, userId).map(AddressEntity::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public java.util.List<Address> findByUserId(UUID userId) {
        return repository.findByUserIdOrderByCreatedAtDesc(userId).stream().map(AddressEntity::toDomain).toList();
    }
}
