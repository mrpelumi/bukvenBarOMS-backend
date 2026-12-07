package com.buven.barOMS.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.Locale;

@Getter
@Setter
@Entity
@NoArgsConstructor
@Table(name = "product")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true, updatable = false)
    private String sku;

    private String ownerId;

    @Column(length = 500)
    private String productImageUrl;

    private String description;

    @Column(nullable = false)
    private String brand;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "category",
            nullable = false,
            foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT)
    )
    private Category category;

    @Column(nullable = false)
    private Boolean active = true;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UnitOfPrice unitOfPrice;

    @Column(nullable = false)
    private Integer minStockLevel;

    @Column(nullable = false)
    private Integer maxStockLevel;

    @Column(nullable = false)
    private Integer reorderLevel;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal costPrice;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal sellingPrice;

    @Column(nullable = false)
    private OffsetDateTime createdAt;

    @Column(nullable = false)
    private OffsetDateTime updatedAt;

    @PrePersist
    void onCreate() {
        OffsetDateTime now = OffsetDateTime.now(ZoneId.of("Africa/Lagos"));
        createdAt = now;
        updatedAt = now;

        if (sku == null || sku.isBlank()){
            sku = "PRD-" + now.getYear() + "-"
                    + codePart(brand, 4) + "-"
                    + codePart(category == null ? null : category.getName(), 4) + "-"
                    + codePart(unitOfPrice, 6) + "-"
                    + Long.toString(System.nanoTime(), 36).toUpperCase(Locale.ROOT);
        }
    }

    @PreUpdate
    void onUpdate(){
        updatedAt = OffsetDateTime.now(ZoneId.of("Africa/Lagos"));
    }

    private String codePart(Object value, int maxLength) {
        if (value == null) {
            return "NA";
        }

        String cleaned = value.toString()
                .toUpperCase(Locale.ROOT)
                .replaceAll("[^A-Z0-9]", "");

        if (cleaned.isBlank()) {
            return "NA";
        }

        return cleaned.substring(0, Math.min(cleaned.length(), maxLength));
    }
}
