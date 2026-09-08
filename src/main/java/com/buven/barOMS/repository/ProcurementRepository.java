package com.buven.barOMS.repository;

import com.buven.barOMS.entity.ProcurementOrder;
import com.buven.barOMS.entity.ProcurementStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProcurementRepository extends JpaRepository<ProcurementOrder, Long> {
    List<ProcurementOrder> findAllByOrderByUpdatedAtDesc();

    List<ProcurementOrder> findTop2ByStatusOrderByUpdatedAtDesc(ProcurementStatus status);

    List<ProcurementOrder> findAllByStatusOrderByUpdatedAtDesc(ProcurementStatus status);

    Optional<ProcurementOrder> findByPurchaseOrderNumberIgnoreCase(String purchaseOrderNumber);
}
