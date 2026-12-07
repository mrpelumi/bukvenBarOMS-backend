package com.buven.barOMS.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryUpdateRequest(
        @NotBlank @Size(max = 80) String name,
        @Pattern(regexp = "^#[0-9a-fA-F]{6}$", message = "Color must be a six-digit hex value such as #1A2B3C") String color,
        Boolean active
) {
}
