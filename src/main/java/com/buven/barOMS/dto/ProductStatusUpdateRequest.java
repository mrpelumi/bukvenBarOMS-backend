package com.buven.barOMS.dto;

import jakarta.validation.constraints.NotNull;

public record ProductStatusUpdateRequest(
        @NotNull Boolean active
) {
}
