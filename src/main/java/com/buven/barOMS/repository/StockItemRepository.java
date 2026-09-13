package com.buven.barOMS.repository;

import com.buven.barOMS.entity.Product;
import com.buven.barOMS.entity.ReceivingLocation;
import com.buven.barOMS.entity.StockItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StockItemRepository extends JpaRepository<StockItem, Long> {
    List<StockItem> findAllByOrderByUpdatedAtDesc();

    Page<StockItem> findAllByOrderByUpdatedAtDesc(Pageable pageable);

    Optional<StockItem> findByProductAndLocation(Product product, ReceivingLocation location);
}
