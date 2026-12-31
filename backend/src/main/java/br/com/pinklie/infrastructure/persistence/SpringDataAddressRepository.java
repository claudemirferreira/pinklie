package br.com.pinklie.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataAddressRepository extends JpaRepository<AddressEntity, UUID> {

    Optional<AddressEntity> findByIdAndUserId(UUID id, UUID userId);

    java.util.List<AddressEntity> findByUserIdOrderByCreatedAtDesc(UUID userId);
}
