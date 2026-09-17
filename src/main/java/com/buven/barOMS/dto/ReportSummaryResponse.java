package com.buven.barOMS.dto;

import java.util.List;

public record ReportSummaryResponse(
        ReportMetricsResponse metrics,
        List<ReportChartPointResponse> revenueCostData,
        List<ReportCompositionPointResponse> costBreakdown,
        List<ReportChartPointResponse> healthData
) {
}
