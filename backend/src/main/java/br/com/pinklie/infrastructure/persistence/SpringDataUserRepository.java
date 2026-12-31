package br.com.pinklie.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataUserRepository extends JpaRepository<UserEntity, UUID> {

    Optional<UserEntity> findByEmail(String email);

    Optional<UserEntity> findByDocument(String document);

    @Query("""
            SELECT u FROM UserEntity u
            WHERE u.role = 'CUSTOMER'
              AND (
                    :query = ''
                    OR LOWER(u.name) LIKE LOWER(CONCAT('%', :query, '%'))
                    OR u.document LIKE CONCAT('%', :digits, '%')
                    OR u.whatsapp LIKE CONCAT('%', :digits, '%')
              )
            ORDER BY u.name
            """)
    List<UserEntity> searchCustomers(@Param("query") String query, @Param("digits") String digits);
}
