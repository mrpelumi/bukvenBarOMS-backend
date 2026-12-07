package com.buven.barOMS.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.Locale;

@Getter
@Setter
@Entity
@NoArgsConstructor
@Table(name = "category", uniqueConstraints = @UniqueConstraint(columnNames = "normalized_name"))
public class Category {
    @Id
    @Column(length = 36, nullable = false, updatable = false)
    private String id;

    @Column(nullable = false, length = 80)
    private String name;

    @Column(name = "normalized_name", nullable = false, length = 80)
    private String normalizedName;

    @Column(nullable = false, length = 7)
    private String color;

    @Column(nullable = false)
    private Boolean active = true;

    @Column(nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(nullable = false)
    private OffsetDateTime updatedAt;

    @PrePersist
    void onCreate() {
        OffsetDateTime now = OffsetDateTime.now(ZoneId.of("Africa/Lagos"));
        createdAt = now;
        updatedAt = now;
        normalizeName();
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = OffsetDateTime.now(ZoneId.of("Africa/Lagos"));
        normalizeName();
    }

    public void normalizeName() {
        if (name != null) {
            name = name.trim();
            normalizedName = name.toLowerCase(Locale.ROOT);
        }
    }
}
