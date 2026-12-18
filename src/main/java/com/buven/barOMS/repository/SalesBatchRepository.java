package com.buven.barOMS.repository;

import com.buven.barOMS.entity.SalesBatch;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public interface SalesBatchRepository extends JpaRepository<SalesBatch, Long> {
    List<SalesBatch> findAllByOrderByCreatedAtDesc();

    Page<SalesBatch> findAllByOrderByCreatedAtDesc(Pageable pageable);

    Page<SalesBatch> findAllByOwnerIdOrderByCreatedAtDesc(String ownerId, Pageable pageable);

    List<SalesBatch> findTop5ByOrderByCreatedAtDesc();

    @Query("""
            select coalesce(sum(batch.totalAmount), 0)
            from SalesBatch batch
            where batch.createdAt >= :start
              and batch.createdAt < :end
            """)
    BigDecimal sumTotalAmountBetween(
            @Param("start") OffsetDateTime start,
            @Param("end") OffsetDateTime end
    );
}
