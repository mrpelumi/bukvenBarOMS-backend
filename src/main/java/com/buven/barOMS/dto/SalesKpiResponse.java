package com.buven.barOMS.dto;

import java.math.BigDecimal;

public record SalesKpiResponse(
        String key,
        String title,
        BigDecimal amount,
        String detail,
        String trend
) {
}
