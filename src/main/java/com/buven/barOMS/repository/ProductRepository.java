package com.buven.barOMS.repository;

import com.buven.barOMS.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {
    boolean existsBySkuIgnoreCase(String sku);

    long countByCategory_Id(String categoryId);

    Optional<Product> findBySkuIgnoreCase(String sku);

    Page<Product> findAllByOrderByUpdatedAtDesc(Pageable pageable);
}
