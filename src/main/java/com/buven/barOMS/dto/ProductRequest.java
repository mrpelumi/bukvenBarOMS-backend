package com.buven.barOMS.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record ProductRequest(
        @NotNull Boolean active,
        @NotBlank String productImageUrl,
        @NotBlank String name,
        @NotBlank String sku,
        String description,
        @NotBlank String category,
        @NotBlank String brand,
        @NotBlank String unitOfPrice,
        @NotNull @DecimalMin(value = "0.01") BigDecimal costPrice,
        @NotNull @DecimalMin(value = "0.01") BigDecimal sellingPrice,
        @NotNull @PositiveOrZero Integer minStockLevel,
        @NotNull @PositiveOrZero Integer reorderLevel,
        @NotNull @Positive Integer maxStockLevel
) {
}
