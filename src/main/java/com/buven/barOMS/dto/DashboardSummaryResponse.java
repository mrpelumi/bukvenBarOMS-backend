package com.buven.barOMS.dto;

import java.util.List;

public record DashboardSummaryResponse(
        DashboardMetricsResponse metrics,
        List<DashboardTrendPointResponse> revenueCostTrendData,
        List<DashboardMetricPointResponse> costBreakdown,
        List<DashboardMetricPointResponse> inventoryMovementData,
        DashboardInventoryHealthResponse inventoryHealth,
        DashboardActionRequiredResponse actionRequired,
        List<DashboardRecentSaleResponse> recentSales
) {
}
