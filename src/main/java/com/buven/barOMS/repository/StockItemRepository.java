package com.buven.barOMS.repository;

import com.buven.barOMS.entity.Product;
import com.buven.barOMS.entity.ReceivingLocation;
import com.buven.barOMS.entity.StockItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface StockItemRepository extends JpaRepository<StockItem, Long> {
    List<StockItem> findAllByOrderByUpdatedAtDesc();

    Page<StockItem> findAllByOrderByUpdatedAtDesc(Pageable pageable);

    @Query("select count(item) from StockItem item " +
            "where item.onHand - item.reserved > item.minStockLevel " +
            "and item.onHand - item.reserved > item.reorderLevel")
    long countInStock();

    @Query("select count(item) from StockItem item " +
            "where item.onHand - item.reserved > 0 " +
            "and (item.onHand - item.reserved <= item.minStockLevel " +
            "or item.onHand - item.reserved <= item.reorderLevel)")
    long countReorderRisk();

    Optional<StockItem> findByProductAndLocation(Product product, ReceivingLocation location);
}
