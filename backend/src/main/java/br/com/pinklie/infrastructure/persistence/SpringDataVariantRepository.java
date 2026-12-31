package br.com.pinklie.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataVariantRepository extends JpaRepository<ProductVariantEntity, UUID> {

    @Query("""
            SELECT v FROM ProductVariantEntity v
            JOIN FETCH v.product
            WHERE v.id = :id
            """)
    Optional<ProductVariantEntity> findDetailedById(@Param("id") UUID id);
}
