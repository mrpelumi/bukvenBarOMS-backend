package com.buven.barOMS.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public record CreateSalesBatchRequest(
        String location,
        @NotEmpty List<@Valid CreateSalesBatchItemRequest> items,
        @NotEmpty List<@Valid CreateSalesBatchPaymentRequest> payments,
        @NotNull @DecimalMin(value = "0.01") BigDecimal totalAmount
) {
}
