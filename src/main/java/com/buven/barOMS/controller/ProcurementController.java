package com.buven.barOMS.controller;

import com.buven.barOMS.dto.PaginatedResponse;
import com.buven.barOMS.dto.ProcurementRequest;
import com.buven.barOMS.dto.ProcurementResponse;
import com.buven.barOMS.dto.ProcurementStatusUpdateRequest;
import com.buven.barOMS.dto.ProcurementUpdateRequest;
import com.buven.barOMS.service.ProcurementService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/procurement")
public class ProcurementController {
    private final ProcurementService procurementService;

    public ProcurementController(ProcurementService procurementService) {
        this.procurementService = procurementService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProcurementResponse createPurchaseOrder(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader,
            @Valid @RequestBody ProcurementRequest request
    ) {
        return procurementService.createPurchaseOrder(request, authorizationHeader);
    }

    @GetMapping
    public PaginatedResponse<ProcurementResponse> getPurchaseOrders(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page
    ) {
        return procurementService.getPurchaseOrders(status, page);
    }

    @GetMapping("/{purchaseOrderNumber}")
    public ProcurementResponse getPurchaseOrderByNumber(@PathVariable String purchaseOrderNumber) {
        return procurementService.getPurchaseOrderByNumber(purchaseOrderNumber);
    }

    @PatchMapping("/{purchaseOrderNumber}")
    public ProcurementResponse updatePurchaseOrderByNumber(
            @PathVariable String purchaseOrderNumber,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader,
            @Valid @RequestBody ProcurementUpdateRequest request
    ) {
        return procurementService.updatePurchaseOrderByNumber(purchaseOrderNumber, request, authorizationHeader);
    }

    @PatchMapping("/{purchaseOrderNumber}/status")
    public ProcurementResponse updatePurchaseOrderStatusByNumber(
            @PathVariable String purchaseOrderNumber,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader,
            @Valid @RequestBody ProcurementStatusUpdateRequest request
    ) {
        return procurementService.updatePurchaseOrderStatusByNumber(purchaseOrderNumber, request, authorizationHeader);
    }
}
