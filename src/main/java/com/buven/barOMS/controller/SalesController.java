package com.buven.barOMS.controller;

import com.buven.barOMS.dto.CreateSalesBatchRequest;
import com.buven.barOMS.dto.SalesBatchResponse;
import com.buven.barOMS.service.SalesBatchService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/sales")
public class SalesController {
    private final SalesBatchService salesBatchService;

    public SalesController(SalesBatchService salesBatchService) {
        this.salesBatchService = salesBatchService;
    }

    @GetMapping("/batches")
    public List<SalesBatchResponse> getSalesBatches() {
        return salesBatchService.getSalesBatches();
    }

    @PostMapping("/batches")
    @ResponseStatus(HttpStatus.CREATED)
    public SalesBatchResponse createSalesBatch(@Valid @RequestBody CreateSalesBatchRequest request) {
        return salesBatchService.createSalesBatch(request);
    }
}
