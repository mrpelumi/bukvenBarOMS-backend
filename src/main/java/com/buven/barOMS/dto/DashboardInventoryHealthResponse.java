package com.buven.barOMS.dto;

import java.math.BigDecimal;

public record DashboardInventoryHealthResponse(
        BigDecimal stockAvailability,
        BigDecimal reorderRisk,
        BigDecimal procurementFulfillment,
        Long availableStockItems,
        Long totalStockItems,
        Long reorderRiskItems,
        Long receivedOrders,
        Long totalOrders
) {
}
