package com.buven.barOMS.repository;

import com.buven.barOMS.entity.StockMovement;
import com.buven.barOMS.entity.StockMovementDirection;
import com.buven.barOMS.entity.StockMovementType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {
    List<StockMovement> findAllByOrderByCreatedAtDesc();

    Page<StockMovement> findAllByOrderByCreatedAtDesc(Pageable pageable);

    Page<StockMovement> findAllByOwnerIdOrderByCreatedAtDesc(String ownerId, Pageable pageable);

    boolean existsByReferenceAndType(String reference, StockMovementType type);

    @Query("""
            select coalesce(sum(m.quantity), 0)
            from StockMovement m
            where m.direction = :direction
              and m.createdAt >= :start
              and m.createdAt < :end
            """)
    Long sumQuantityByDirectionBetween(
            @Param("direction") StockMovementDirection direction,
            @Param("start") OffsetDateTime start,
            @Param("end") OffsetDateTime end
    );

    @Query("""
            select coalesce(sum(m.quantity), 0)
            from StockMovement m
            where m.createdAt >= :start
              and m.createdAt < :end
            """)
    Long sumQuantityBetween(
            @Param("start") OffsetDateTime start,
            @Param("end") OffsetDateTime end
    );

    @Query("""
            select m.product.name, coalesce(sum(m.quantity), 0)
            from StockMovement m
            where m.createdAt >= :start
              and m.createdAt < :end
            group by m.product.name
            order by coalesce(sum(m.quantity), 0) desc
            """)
    List<Object[]> sumQuantityByProductBetween(
            @Param("start") OffsetDateTime start,
            @Param("end") OffsetDateTime end,
            Pageable pageable
    );

    @Query("""
            select coalesce(sum(m.quantity), 0)
            from StockMovement m
            where m.type = :type
              and m.createdAt >= :start
              and m.createdAt < :end
            """)
    Long sumQuantityByTypeBetween(
            @Param("type") StockMovementType type,
            @Param("start") OffsetDateTime start,
            @Param("end") OffsetDateTime end
    );
}
