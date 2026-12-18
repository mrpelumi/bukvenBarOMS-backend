package com.buven.barOMS.dto;

public record UnitOfPriceResponse(
        String value,
        String label,
        int volumeMilliliters
) {
}
