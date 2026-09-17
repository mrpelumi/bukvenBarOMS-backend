package com.buven.barOMS.dto;

import java.math.BigDecimal;

public record InventoryKpiValuesResponse(
        BigDecimal stockValue,
        Long unitsOnHand,
        Long lowStock,
        Long outOfStock,
        Long stockReceived,
        Long stockIssued
) {
}
