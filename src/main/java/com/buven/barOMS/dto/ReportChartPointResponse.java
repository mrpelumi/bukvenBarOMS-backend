package com.buven.barOMS.dto;

import java.math.BigDecimal;

public record ReportChartPointResponse(
        String label,
        BigDecimal value
) {
}
