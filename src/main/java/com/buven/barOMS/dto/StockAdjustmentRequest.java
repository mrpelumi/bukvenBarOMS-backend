package com.buven.barOMS.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record StockAdjustmentRequest(
        @NotBlank(message = "Product SKU is required")
        String productSku,

        @NotBlank(message = "Location is required")
        String location,

        @NotBlank(message = "Adjustment reason is required")
        String reason,

        @NotNull(message = "Adjustment quantity is required")
        @Min(value = 0, message = "Adjustment quantity cannot be negative")
        Integer quantity,

        @Min(value = 0, message = "System quantity cannot be negative")
        Integer systemQuantity,

        @Min(value = 0, message = "Actual quantity cannot be negative")
        Integer actualQuantity,

        String notes
) {
}
