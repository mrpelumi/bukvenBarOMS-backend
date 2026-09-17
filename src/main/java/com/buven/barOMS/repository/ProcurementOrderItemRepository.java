package com.buven.barOMS.repository;

import com.buven.barOMS.entity.ProcurementOrderItem;
import com.buven.barOMS.entity.ProcurementStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Collection;

public interface ProcurementOrderItemRepository extends JpaRepository<ProcurementOrderItem, Long> {
    @Query("""
            select coalesce(sum(item.unitCost * item.quantity), 0)
            from ProcurementOrderItem item
            where item.procurementOrder.createdAt >= :start
              and item.procurementOrder.createdAt < :end
              and item.procurementOrder.status not in :excludedStatuses
            """)
    BigDecimal sumCostBetweenExcludingStatuses(
            @Param("start") OffsetDateTime start,
            @Param("end") OffsetDateTime end,
            @Param("excludedStatuses") Collection<ProcurementStatus> excludedStatuses
    );

    @Query("""
            select coalesce(sum(item.unitCost * item.quantity), 0)
            from ProcurementOrderItem item
            where item.procurementOrder.createdAt >= :start
              and item.procurementOrder.createdAt < :end
              and item.procurementOrder.status in :statuses
            """)
    BigDecimal sumCostByStatusesBetween(
            @Param("start") OffsetDateTime start,
            @Param("end") OffsetDateTime end,
            @Param("statuses") Collection<ProcurementStatus> statuses
    );
}
