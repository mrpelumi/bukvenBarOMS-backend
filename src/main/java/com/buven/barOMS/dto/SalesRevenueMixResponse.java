package com.buven.barOMS.dto;

import java.math.BigDecimal;

public record SalesRevenueMixResponse(
        String id,
        String label,
        BigDecimal value,
        BigDecimal amount
) {
}
