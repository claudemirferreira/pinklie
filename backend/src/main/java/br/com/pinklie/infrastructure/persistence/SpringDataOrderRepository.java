package br.com.pinklie.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataOrderRepository extends JpaRepository<OrderEntity, UUID> {

    @Query("""
            SELECT DISTINCT o FROM OrderEntity o
            LEFT JOIN FETCH o.items
            WHERE o.orderNumber = :orderNumber
            """)
    Optional<OrderEntity> findDetailedByOrderNumber(@Param("orderNumber") String orderNumber);

    @Query("""
            SELECT DISTINCT o FROM OrderEntity o
            LEFT JOIN FETCH o.items
            WHERE o.orderNumber = :orderNumber AND o.userId = :userId
            """)
    Optional<OrderEntity> findDetailedByOrderNumberAndUserId(
            @Param("orderNumber") String orderNumber,
            @Param("userId") UUID userId
    );

    @Query("""
            SELECT DISTINCT o FROM OrderEntity o
            LEFT JOIN FETCH o.items
            WHERE o.userId = :userId
            ORDER BY o.createdAt DESC
            """)
    List<OrderEntity> findDetailedByUserId(@Param("userId") UUID userId);

    @Query("""
            SELECT DISTINCT o FROM OrderEntity o
            LEFT JOIN FETCH o.items
            WHERE o.id = :id
            """)
    Optional<OrderEntity> findDetailedById(@Param("id") UUID id);

    @Query("""
            SELECT DISTINCT o FROM OrderEntity o
            LEFT JOIN FETCH o.items
            WHERE o.status = :status
            """)
    List<OrderEntity> findDetailedByStatus(@Param("status") String status);

    @Query("""
            SELECT DISTINCT o FROM OrderEntity o
            LEFT JOIN FETCH o.items
            ORDER BY o.createdAt DESC
            """)
    List<OrderEntity> findAllDetailed();

    @Query("""
            SELECT DISTINCT o FROM OrderEntity o
            LEFT JOIN FETCH o.items
            WHERE o.status = :status
            ORDER BY o.createdAt DESC
            """)
    List<OrderEntity> findDetailedByStatusOrdered(@Param("status") String status);

    @Query("""
            SELECT DISTINCT o FROM OrderEntity o
            LEFT JOIN FETCH o.items
            WHERE o.channel = :channel
            ORDER BY o.createdAt DESC
            """)
    List<OrderEntity> findDetailedByChannel(@Param("channel") String channel);

    @Query("""
            SELECT DISTINCT o FROM OrderEntity o
            LEFT JOIN FETCH o.items
            WHERE o.status = :status AND o.channel = :channel
            ORDER BY o.createdAt DESC
            """)
    List<OrderEntity> findDetailedByStatusAndChannel(@Param("status") String status, @Param("channel") String channel);
}
