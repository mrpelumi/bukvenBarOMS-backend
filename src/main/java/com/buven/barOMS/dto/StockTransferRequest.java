package com.buven.barOMS.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record StockTransferRequest(
        @NotBlank(message = "Product SKU is required")
        String productSku,

        @NotBlank(message = "Source location is required")
        String fromLocation,

        @NotBlank(message = "Destination location is required")
        String toLocation,

        @NotNull(message = "Transfer quantity is required")
        @Min(value = 1, message = "Transfer quantity must be greater than zero")
        Integer quantity,

        String notes
) {
}
