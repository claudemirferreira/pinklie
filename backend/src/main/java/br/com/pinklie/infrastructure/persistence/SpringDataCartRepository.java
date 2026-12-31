package br.com.pinklie.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataCartRepository extends JpaRepository<CartEntity, UUID> {

    Optional<CartEntity> findByAnonymousToken(String anonymousToken);

    Optional<CartEntity> findByUserId(UUID userId);

    @Query("""
            SELECT DISTINCT c FROM CartEntity c
            LEFT JOIN FETCH c.items
            WHERE c.anonymousToken = :token
            """)
    Optional<CartEntity> findDetailedByAnonymousToken(@Param("token") String token);

    @Query("""
            SELECT DISTINCT c FROM CartEntity c
            LEFT JOIN FETCH c.items
            WHERE c.userId = :userId
            """)
    Optional<CartEntity> findDetailedByUserId(@Param("userId") UUID userId);

    @Query("""
            SELECT DISTINCT c FROM CartEntity c
            LEFT JOIN FETCH c.items
            WHERE c.id = :id
            """)
    Optional<CartEntity> findDetailedById(@Param("id") UUID id);
}
