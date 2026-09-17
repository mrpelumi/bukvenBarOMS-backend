package com.buven.barOMS.controller;

import com.buven.barOMS.dto.InventoryOverviewResponse;
import com.buven.barOMS.dto.PaginatedResponse;
import com.buven.barOMS.dto.StockAdjustmentRequest;
import com.buven.barOMS.dto.StockItemResponse;
import com.buven.barOMS.dto.StockMovementResponse;
import com.buven.barOMS.dto.StockTransferRequest;
import jakarta.validation.Valid;
import com.buven.barOMS.service.InventoryOverviewService;
import com.buven.barOMS.service.StockItemService;
import com.buven.barOMS.service.StockMovementService;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/inventory")
public class InventoryController {
    private final InventoryOverviewService inventoryOverviewService;
    private final StockItemService stockItemService;
    private final StockMovementService stockMovementService;

    public InventoryController(
            InventoryOverviewService inventoryOverviewService,
            StockItemService stockItemService,
            StockMovementService stockMovementService
    ) {
        this.inventoryOverviewService = inventoryOverviewService;
        this.stockItemService = stockItemService;
        this.stockMovementService = stockMovementService;
    }

    @GetMapping
    public PaginatedResponse<StockItemResponse> getStockItems(@RequestParam(defaultValue = "0") int page) {
        return stockItemService.getStockItems(page);
    }

    @GetMapping("/movements")
    public PaginatedResponse<StockMovementResponse> getStockMovements(@RequestParam(defaultValue = "0") int page) {
        return stockMovementService.getStockMovements(page);
    }

    @GetMapping("/overview")
    public InventoryOverviewResponse getInventoryOverview(
            @RequestParam(defaultValue = "7-days") String movementPeriod
    ) {
        return inventoryOverviewService.getInventoryOverview(movementPeriod);
    }

    @PostMapping("/transfers")
    public List<StockMovementResponse> createStockTransfer(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader,
            @Valid @RequestBody StockTransferRequest request
    ) {
        return stockItemService.transferStock(request, authorizationHeader);
    }

    @PostMapping("/adjustments")
    public StockMovementResponse createStockAdjustment(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader,
            @Valid @RequestBody StockAdjustmentRequest request
    ) {
        return stockItemService.adjustStock(request, authorizationHeader);
    }
}
