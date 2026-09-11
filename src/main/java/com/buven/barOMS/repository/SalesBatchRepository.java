package com.buven.barOMS.repository;

import com.buven.barOMS.entity.SalesBatch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SalesBatchRepository extends JpaRepository<SalesBatch, Long> {
    List<SalesBatch> findAllByOrderByCreatedAtDesc();
}
