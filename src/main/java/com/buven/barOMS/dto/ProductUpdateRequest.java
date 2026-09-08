package com.buven.barOMS.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProductUpdateRequest(
        Boolean active,
        @Size(min = 1, max = 500) String productImageUrl,
        String description,
        @Size(min = 1) String brand,
        @DecimalMin(value = "0.01") BigDecimal costPrice,
        @DecimalMin(value = "0.01") BigDecimal sellingPrice,
        @PositiveOrZero Integer minStockLevel,
        @PositiveOrZero Integer reorderLevel,
        @Positive Integer maxStockLevel
) {
}
