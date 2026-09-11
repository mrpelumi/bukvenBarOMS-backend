package com.buven.barOMS.dto;

import jakarta.validation.constraints.NotBlank;

public record ExpenseStatusUpdateRequest(
        @NotBlank String status
) {
}
