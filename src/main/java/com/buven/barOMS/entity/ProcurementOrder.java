package com.buven.barOMS.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Getter
@Setter
@Entity
@NoArgsConstructor
@Table(name = "procurement_order")
public class ProcurementOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(nullable = false, unique = true, updatable = false)
    private String purchaseOrderNumber;

    private String ownerId;

    @Column(nullable = false)
    private String purchaseNeed;

    @Column(nullable = false)
    private String supplier;

    @Column(nullable = false)
    private LocalDate expectedDelivery;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReceivingLocation receivingLocation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProcurementStatus status = ProcurementStatus.PENDING_APPROVAL;

    @Column(nullable = false)
    private Boolean stockPosted = false;

    @OneToMany(mappedBy = "procurementOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProcurementOrderItem> items = new ArrayList<>();

    @Column(nullable = false)
    private OffsetDateTime createdAt;

    @Column(nullable = false)
    private OffsetDateTime updatedAt;

    public void addItem(ProcurementOrderItem item) {
        items.add(item);
        item.setProcurementOrder(this);
    }

    public void replaceItems(List<ProcurementOrderItem> nextItems) {
        items.clear();
        nextItems.forEach(this::addItem);
    }

    @PrePersist
    void onCreate() {
        OffsetDateTime now = OffsetDateTime.now(ZoneId.of("Africa/Lagos"));
        createdAt = now;
        updatedAt = now;

        if (purchaseOrderNumber == null || purchaseOrderNumber.isBlank()) {
            purchaseOrderNumber = "PO-" + now.getYear() + "-"
                    + Long.toString(System.nanoTime(), 36).toUpperCase(Locale.ROOT);
        }
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = OffsetDateTime.now(ZoneId.of("Africa/Lagos"));
    }
}
