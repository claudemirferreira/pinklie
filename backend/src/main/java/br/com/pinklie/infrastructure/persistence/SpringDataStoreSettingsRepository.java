package br.com.pinklie.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SpringDataStoreSettingsRepository extends JpaRepository<StoreSettingsEntity, UUID> {
}
