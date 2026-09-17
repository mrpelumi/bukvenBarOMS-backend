package com.buven.barOMS.dto;

import java.math.BigDecimal;

public record DashboardMetricPointResponse(
        String label,
        BigDecimal value
) {
}
