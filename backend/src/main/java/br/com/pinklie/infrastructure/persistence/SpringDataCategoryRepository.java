package br.com.pinklie.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface SpringDataCategoryRepository extends JpaRepository<CategoryEntity, UUID> {

    List<CategoryEntity> findByActiveTrueOrderByNameAsc();

    @Query("""
            SELECT DISTINCT v.size FROM ProductVariantEntity v
            JOIN v.product p
            WHERE p.active = TRUE AND v.stock > 0
            ORDER BY v.size
            """)
    List<String> findAvailableSizes();

    @Query("""
            SELECT DISTINCT v.color FROM ProductVariantEntity v
            JOIN v.product p
            WHERE p.active = TRUE AND v.stock > 0
            ORDER BY v.color
            """)
    List<String> findAvailableColors();
}
