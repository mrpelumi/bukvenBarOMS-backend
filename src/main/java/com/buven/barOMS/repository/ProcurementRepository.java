package com.buven.barOMS.repository;

import com.buven.barOMS.entity.ProcurementOrder;
import com.buven.barOMS.entity.ProcurementStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProcurementRepository extends JpaRepository<ProcurementOrder, Long> {
    List<ProcurementOrder> findAllByOrderByUpdatedAtDesc();

    Page<ProcurementOrder> findAllByOrderByUpdatedAtDesc(Pageable pageable);

    List<ProcurementOrder> findTop2ByStatusOrderByUpdatedAtDesc(ProcurementStatus status);

    List<ProcurementOrder> findAllByStatusOrderByUpdatedAtDesc(ProcurementStatus status);

    Page<ProcurementOrder> findAllByStatusOrderByUpdatedAtDesc(ProcurementStatus status, Pageable pageable);

    Optional<ProcurementOrder> findByPurchaseOrderNumberIgnoreCase(String purchaseOrderNumber);

    Long countByStatus(ProcurementStatus status);
}
