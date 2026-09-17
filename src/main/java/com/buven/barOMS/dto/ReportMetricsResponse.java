package com.buven.barOMS.dto;

import java.math.BigDecimal;

public record ReportMetricsResponse(
        BigDecimal revenue,
        BigDecimal salesCost,
        BigDecimal expensesCost,
        BigDecimal procurementCost,
        BigDecimal stockValue,
        BigDecimal grossProfit,
        BigDecimal netProfit,
        BigDecimal grossMargin,
        BigDecimal netMargin
) {
}
