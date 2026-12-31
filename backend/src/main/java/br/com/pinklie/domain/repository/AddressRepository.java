package br.com.pinklie.domain.repository;

import br.com.pinklie.domain.model.Address;

import java.util.Optional;
import java.util.UUID;

public interface AddressRepository {

    Address save(Address address);

    Optional<Address> findByIdAndUserId(UUID id, UUID userId);

    java.util.List<Address> findByUserId(UUID userId);
}
