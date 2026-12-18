package com.buven.barOMS.controller;

import com.buven.barOMS.dto.CreateSalesBatchRequest;
import com.buven.barOMS.dto.PaginatedResponse;
import com.buven.barOMS.dto.SalesBatchResponse;
import com.buven.barOMS.dto.SalesPerformanceResponse;
import com.buven.barOMS.service.SalesBatchService;
import com.buven.barOMS.service.SalesPerformanceService;
import com.buven.barOMS.service.KeycloakAdminService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/sales")
public class SalesController {
    private final SalesBatchService salesBatchService;
    private final SalesPerformanceService salesPerformanceService;
    private final KeycloakAdminService keycloakAdminService;

    public SalesController(SalesBatchService salesBatchService, SalesPerformanceService salesPerformanceService,
                           KeycloakAdminService keycloakAdminService) {
        this.salesBatchService = salesBatchService;
        this.salesPerformanceService = salesPerformanceService;
        this.keycloakAdminService = keycloakAdminService;
    }

    @GetMapping("/performance")
    public SalesPerformanceResponse getSalesPerformance(
            @RequestParam(defaultValue = "7-days") String trendPeriod
    ) {
        return salesPerformanceService.getSalesPerformance(trendPeriod);
    }

    @GetMapping({"/batches", "/transactions"})
    public PaginatedResponse<SalesBatchResponse> getSalesBatches(
            @RequestParam(defaultValue = "0") int page,
            @AuthenticationPrincipal Jwt jwt
    ) {
        if (jwt == null || jwt.getSubject() == null || jwt.getSubject().isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "A valid Keycloak access token is required.");
        }
        boolean admin = keycloakAdminService.isAdmin(jwt.getSubject());
        return salesBatchService.getSalesBatchesForUser(page, jwt.getSubject(), admin);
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
