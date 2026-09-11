package com.buven.barOMS.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public record ProcurementUpdateRequest(
        @NotBlank String purchaseNeed,
        @NotBlank String supplier,
        @NotNull @FutureOrPresent LocalDate expectedDelivery,
        @NotBlank String receivingLocation,
        @NotBlank String status,
        @NotEmpty List<@Valid ProcurementOrderItemRequest> items
) {
}
