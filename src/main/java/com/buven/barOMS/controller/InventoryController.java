package com.buven.barOMS.controller;

import com.buven.barOMS.dto.StockAdjustmentRequest;
import com.buven.barOMS.dto.StockItemResponse;
import com.buven.barOMS.dto.StockMovementResponse;
import com.buven.barOMS.dto.StockTransferRequest;
import jakarta.validation.Valid;
import com.buven.barOMS.service.StockItemService;
import com.buven.barOMS.service.StockMovementService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/inventory")
public class InventoryController {
    private final StockItemService stockItemService;
    private final StockMovementService stockMovementService;

    public InventoryController(StockItemService stockItemService, StockMovementService stockMovementService) {
        this.stockItemService = stockItemService;
        this.stockMovementService = stockMovementService;
    }

    @GetMapping
    public List<StockItemResponse> getStockItems() {
        return stockItemService.getStockItems();
    }

    @GetMapping("/movements")
    public List<StockMovementResponse> getStockMovements() {
        return stockMovementService.getStockMovements();
    }

    @PostMapping("/transfers")
    public List<StockMovementResponse> createStockTransfer(@Valid @RequestBody StockTransferRequest request) {
        return stockItemService.transferStock(request);
    }

    @PostMapping("/adjustments")
    public StockMovementResponse createStockAdjustment(@Valid @RequestBody StockAdjustmentRequest request) {
        return stockItemService.adjustStock(request);
    }
}
