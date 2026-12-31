package br.com.pinklie.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataProductRepository extends JpaRepository<ProductEntity, UUID> {

    @Query("""
            SELECT DISTINCT p FROM ProductEntity p
            JOIN FETCH p.category c
            LEFT JOIN FETCH p.images
            LEFT JOIN FETCH p.variants
            WHERE p.active = TRUE
              AND (:query = '' OR LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%'))
                   OR LOWER(p.code) LIKE LOWER(CONCAT('%', :query, '%'))
                   OR LOWER(p.slug) LIKE LOWER(CONCAT('%', :query, '%')))
              AND (:categorySlug = '' OR c.slug = :categorySlug)
              AND (:minPrice IS NULL OR p.wholesalePrice >= :minPrice)
              AND (:maxPrice IS NULL OR p.wholesalePrice <= :maxPrice)
              AND (:size = '' OR EXISTS (
                    SELECT 1 FROM ProductVariantEntity v
                    WHERE v.product = p AND LOWER(v.size) = LOWER(:size) AND v.stock > 0
              ))
              AND (:color = '' OR EXISTS (
                    SELECT 1 FROM ProductVariantEntity v
                    WHERE v.product = p AND LOWER(v.color) = LOWER(:color) AND v.stock > 0
              ))
            ORDER BY p.name
            """)
    List<ProductEntity> searchActive(
            @Param("query") String query,
            @Param("categorySlug") String categorySlug,
            @Param("size") String size,
            @Param("color") String color,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice
    );

    @Query("""
            SELECT DISTINCT p FROM ProductEntity p
            LEFT JOIN FETCH p.images
            LEFT JOIN FETCH p.variants
            WHERE p.slug = :slug AND p.active = TRUE
            """)
    Optional<ProductEntity> findActiveBySlug(@Param("slug") String slug);

    @Query("""
            SELECT DISTINCT p FROM ProductEntity p
            LEFT JOIN FETCH p.category
            LEFT JOIN FETCH p.images
            LEFT JOIN FETCH p.variants
            ORDER BY p.name
            """)
    List<ProductEntity> findAllDetailed();

    @Query("""
            SELECT DISTINCT p FROM ProductEntity p
            LEFT JOIN FETCH p.category
            LEFT JOIN FETCH p.images
            LEFT JOIN FETCH p.variants
            WHERE p.id = :id
            """)
    Optional<ProductEntity> findDetailedById(@Param("id") UUID id);

    boolean existsByCodeIgnoreCase(String code);

    boolean existsBySlugIgnoreCase(String slug);

    boolean existsByCodeIgnoreCaseAndIdNot(String code, UUID id);

    boolean existsBySlugIgnoreCaseAndIdNot(String slug, UUID id);
}
