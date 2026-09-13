package com.buven.barOMS.repository;

import com.buven.barOMS.entity.SalesBatchItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public interface SalesBatchItemRepository extends JpaRepository<SalesBatchItem, Long> {
    @Query("""
            select item.product.category, coalesce(sum(item.lineTotal), 0)
            from SalesBatchItem item
            where item.salesBatch.createdAt >= :start
              and item.salesBatch.createdAt < :end
            group by item.product.category
            """)
    List<Object[]> sumRevenueByCategoryBetween(
            @Param("start") OffsetDateTime start,
            @Param("end") OffsetDateTime end
    );

    @Query("""
            select coalesce(sum(item.product.costPrice * item.quantity), 0)
            from SalesBatchItem item
            where item.salesBatch.createdAt >= :start
              and item.salesBatch.createdAt < :end
            """)
    BigDecimal sumEstimatedCostBetween(
            @Param("start") OffsetDateTime start,
            @Param("end") OffsetDateTime end
    );
}
