package com.buven.barOMS.repository;

import com.buven.barOMS.entity.StockMovement;
import com.buven.barOMS.entity.StockMovementType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {
    List<StockMovement> findAllByOrderByCreatedAtDesc();

    boolean existsByReferenceAndType(String reference, StockMovementType type);
}
