package com.buven.barOMS.dto;

import java.math.BigDecimal;

public record DashboardTrendPointResponse(
        String label,
        BigDecimal revenue,
        BigDecimal salesCost
) {
}
