package com.buven.barOMS.controller;

import com.buven.barOMS.dto.PaginatedResponse;
import com.buven.barOMS.dto.ProductRequest;
import com.buven.barOMS.dto.ProductResponse;
import com.buven.barOMS.dto.ProductStatusUpdateRequest;
import com.buven.barOMS.dto.ProductUpdateRequest;
import com.buven.barOMS.dto.UnitOfPriceResponse;
import com.buven.barOMS.entity.UnitOfPrice;
import com.buven.barOMS.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse createProduct(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader,
            @Valid @RequestBody ProductRequest request
    ) {
        return productService.createProduct(request, authorizationHeader);
    }

    @GetMapping
    public PaginatedResponse<ProductResponse> getProducts(@RequestParam(defaultValue = "0") int page) {
        return productService.getProducts(page);
    }

    @GetMapping("/unit-of-price")
    public List<UnitOfPriceResponse> getUnitOfPriceOptions() {
        return Arrays.stream(UnitOfPrice.values())
                .map(unit -> new UnitOfPriceResponse(
                        unit.name(),
                        unit.getUnitLabel(),
                        unit.getVolumeMilliliters()
                ))
                .toList();
    }

    @GetMapping("/{sku}")
    public ProductResponse getProductBySku(@PathVariable String sku) {
        return productService.getProductBySku(sku);
    }

    @PatchMapping("/{sku}")
    public ProductResponse updateProductBySku(
            @PathVariable String sku,
            @Valid @RequestBody ProductUpdateRequest request
    ) {
        return productService.updateProductBySku(sku, request);
    }

    @PatchMapping("/{sku}/status")
    public ProductResponse updateProductStatusBySku(
            @PathVariable String sku,
            @Valid @RequestBody ProductStatusUpdateRequest request
    ) {
        return productService.updateProductStatusBySku(sku, request);
    }
}
