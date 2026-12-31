package br.com.pinklie.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "products")
public class ProductEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id")
    private CategoryEntity category;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String slug;

    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private String description;

    @Column(name = "wholesale_price", nullable = false)
    private BigDecimal wholesalePrice;

    @Column(nullable = false)
    private boolean active;

    @OneToMany(mappedBy = "product")
    @OrderBy("sortOrder ASC")
    private Set<ProductImageEntity> images = new LinkedHashSet<>();

    @OneToMany(mappedBy = "product")
    private Set<ProductVariantEntity> variants = new LinkedHashSet<>();

    public UUID getId() {
        return id;
    }

    public CategoryEntity getCategory() {
        return category;
    }

    public String getName() {
        return name;
    }

    public String getSlug() {
        return slug;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getWholesalePrice() {
        return wholesalePrice;
    }

    public boolean isActive() {
        return active;
    }

    public Set<ProductImageEntity> getImages() {
        return images;
    }

    public Set<ProductVariantEntity> getVariants() {
        return variants;
    }
}
