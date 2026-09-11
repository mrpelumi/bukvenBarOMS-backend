package com.buven.barOMS.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ExpenseRequest(
        @NotBlank String category,
        @NotNull LocalDate expenseDate,
        @NotBlank String requester,
        @NotNull @DecimalMin(value = "0.01") BigDecimal amount,
        @NotBlank String description,
        @NotBlank String status
) {
}
