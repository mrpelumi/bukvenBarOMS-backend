package com.buven.barOMS.service;

import com.buven.barOMS.dto.StockMovementResponse;
import com.buven.barOMS.mapper.StockMovementMapper;
import com.buven.barOMS.repository.StockMovementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StockMovementService {
    private final StockMovementRepository stockMovementRepository;
    private final StockMovementMapper stockMovementMapper;

    public StockMovementService(
            StockMovementRepository stockMovementRepository,
            StockMovementMapper stockMovementMapper
    ) {
        this.stockMovementRepository = stockMovementRepository;
        this.stockMovementMapper = stockMovementMapper;
    }

    @Transactional(readOnly = true)
    public List<StockMovementResponse> getStockMovements() {
        return stockMovementRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(stockMovementMapper::toResponse)
                .toList();
    }
}
