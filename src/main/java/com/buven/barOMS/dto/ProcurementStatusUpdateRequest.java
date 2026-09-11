package com.buven.barOMS.dto;

import jakarta.validation.constraints.NotBlank;

public record ProcurementStatusUpdateRequest(
        @NotBlank String status
) {
}
