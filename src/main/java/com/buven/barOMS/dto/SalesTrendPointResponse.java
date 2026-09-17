package com.buven.barOMS.dto;

import java.math.BigDecimal;

public record SalesTrendPointResponse(
        String label,
        BigDecimal value
) {
}
