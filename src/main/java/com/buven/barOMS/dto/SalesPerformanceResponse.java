package com.buven.barOMS.dto;

import java.util.List;

public record SalesPerformanceResponse(
        List<SalesKpiResponse> kpis,
        List<SalesTrendPointResponse> salesTrendData,
        List<SalesRevenueMixResponse> revenueMixData
) {
}
