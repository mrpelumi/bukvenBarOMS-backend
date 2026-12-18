package com.buven.barOMS.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Getter
@Setter
@Entity
@NoArgsConstructor
@Table(name = "sales_batch")
public class SalesBatch {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(nullable = false, unique = true, updatable = false)
    private String batchNumber;

    private String ownerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SalesBatchStatus status = SalesBatchStatus.COMPLETED;

    @Enumerated(EnumType.STRING)
    private ReceivingLocation location;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal totalAmount;

    @OneToMany(mappedBy = "salesBatch", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<SalesBatchItem> items = new ArrayList<>();

    @OneToMany(mappedBy = "salesBatch", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<SalesBatchPayment> payments = new ArrayList<>();

    @Column(nullable = false)
    private OffsetDateTime createdAt;

    @Column(nullable = false)
    private OffsetDateTime updatedAt;

    public void addItem(SalesBatchItem item) {
        items.add(item);
        item.setSalesBatch(this);
    }

    public void addPayment(SalesBatchPayment payment) {
        payments.add(payment);
        payment.setSalesBatch(this);
    }

    @PrePersist
    void onCreate() {
        OffsetDateTime now = OffsetDateTime.now(ZoneId.of("Africa/Lagos"));
        createdAt = now;
        updatedAt = now;

        if (batchNumber == null || batchNumber.isBlank()) {
            batchNumber = "SAL-BAT-" + now.getYear() + "-"
                    + Long.toString(System.nanoTime(), 36).toUpperCase(Locale.ROOT);
        }
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = OffsetDateTime.now(ZoneId.of("Africa/Lagos"));
    }
}
