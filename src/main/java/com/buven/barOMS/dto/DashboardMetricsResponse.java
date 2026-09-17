package com.buven.barOMS.dto;

import java.math.BigDecimal;

public record DashboardMetricsResponse(
        BigDecimal revenue,
        BigDecimal salesCost,
        BigDecimal grossProfit,
        BigDecimal expenses,
        BigDecimal netProfit,
        BigDecimal netMargin,
        BigDecimal stockValue,
        BigDecimal procurementPending,
        Long stockReceived,
        Long stockSold,
        Long stockAdjusted
) {
}
