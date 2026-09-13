package com.buven.barOMS.service;

import com.buven.barOMS.dto.PaginatedResponse;
import com.buven.barOMS.dto.StockMovementResponse;
import com.buven.barOMS.mapper.StockMovementMapper;
import com.buven.barOMS.repository.StockMovementRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    public PaginatedResponse<StockMovementResponse> getStockMovements(int page) {
        return PaginatedResponse.from(stockMovementRepository.findAllByOrderByCreatedAtDesc(pageable(page))
                .map(stockMovementMapper::toResponse));
    }

    private PageRequest pageable(int page) {
        return PageRequest.of(Math.max(page, 0), 10);
    }
}
