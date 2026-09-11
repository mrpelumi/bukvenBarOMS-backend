package com.buven.barOMS.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreateSalesBatchPaymentRequest(
        @NotBlank String method,
        @NotNull @DecimalMin(value = "0.01") BigDecimal amount
) {
}
