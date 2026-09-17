package com.buven.barOMS.controller;

import com.buven.barOMS.dto.CreateSalesBatchRequest;
import com.buven.barOMS.dto.PaginatedResponse;
import com.buven.barOMS.dto.SalesBatchResponse;
import com.buven.barOMS.dto.SalesPerformanceResponse;
import com.buven.barOMS.service.SalesBatchService;
import com.buven.barOMS.service.SalesPerformanceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/sales")
public class SalesController {
    private final SalesBatchService salesBatchService;
    private final SalesPerformanceService salesPerformanceService;

    public SalesController(SalesBatchService salesBatchService, SalesPerformanceService salesPerformanceService) {
        this.salesBatchService = salesBatchService;
        this.salesPerformanceService = salesPerformanceService;
    }

    @GetMapping("/performance")
    public SalesPerformanceResponse getSalesPerformance(
            @RequestParam(defaultValue = "7-days") String trendPeriod
    ) {
        return salesPerformanceService.getSalesPerformance(trendPeriod);
    }

    @GetMapping("/batches")
    public PaginatedResponse<SalesBatchResponse> getSalesBatches(@RequestParam(defaultValue = "0") int page) {
        return salesBatchService.getSalesBatches(page);
    }

    @PostMapping("/batches")
    @ResponseStatus(HttpStatus.CREATED)
    public SalesBatchResponse createSalesBatch(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader,
            @Valid @RequestBody CreateSalesBatchRequest request
    ) {
        return salesBatchService.createSalesBatch(request, authorizationHeader);
    }
}
