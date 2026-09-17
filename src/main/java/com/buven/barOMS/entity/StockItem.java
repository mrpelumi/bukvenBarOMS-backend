package com.buven.barOMS.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.time.ZoneId;

@Getter
@Setter
@Entity
@NoArgsConstructor
@Table(
        name = "stock_item",
        uniqueConstraints = @UniqueConstraint(columnNames = {"product_id", "location"})
)
public class StockItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    private String ownerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReceivingLocation location;

    @Column(nullable = false)
    private Integer onHand = 0;

    @Column(nullable = false)
    private Integer reserved = 0;

    @Column(nullable = false)
    private Integer minStockLevel = 0;

    @Column(nullable = false)
    private Integer reorderLevel = 0;

    @Column(nullable = false)
    private Integer maxStockLevel = 0;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal averageUnitCost = BigDecimal.ZERO;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal lastUnitCost = BigDecimal.ZERO;

    @Column(nullable = false)
    private OffsetDateTime createdAt;

    @Column(nullable = false)
    private OffsetDateTime updatedAt;

    public Integer getAvailable() {
        return onHand - reserved;
    }

    public StockStatus getStatus() {
        int available = getAvailable();

        if (available <= 0) {
            return StockStatus.OUT_OF_STOCK;
        }
        if (available <= minStockLevel) {
            return StockStatus.CRITICAL;
        }
        if (available <= reorderLevel) {
            return StockStatus.LOW;
        }

        return StockStatus.IN_STOCK;
    }

    public void receive(Integer quantity, BigDecimal unitCost) {
        BigDecimal currentValue = averageUnitCost.multiply(BigDecimal.valueOf(onHand));
        BigDecimal receivedValue = unitCost.multiply(BigDecimal.valueOf(quantity));
        int nextOnHand = onHand + quantity;

        averageUnitCost = currentValue.add(receivedValue)
                .divide(BigDecimal.valueOf(nextOnHand), 2, RoundingMode.HALF_UP);
        lastUnitCost = unitCost;
        onHand = nextOnHand;
    }

    public void issue(Integer quantity) {
        onHand -= quantity;
    }

    @PrePersist
    void onCreate() {
        OffsetDateTime now = OffsetDateTime.now(ZoneId.of("Africa/Lagos"));
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = OffsetDateTime.now(ZoneId.of("Africa/Lagos"));
    }
}
