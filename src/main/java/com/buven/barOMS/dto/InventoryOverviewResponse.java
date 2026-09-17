package com.buven.barOMS.dto;

import java.util.List;

public record InventoryOverviewResponse(
        InventoryKpiValuesResponse kpis,
        List<InventoryChartPointResponse> stockMovementData,
        List<InventoryChartPointResponse> topMovingProductData
) {
}
