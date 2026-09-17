package com.buven.barOMS.dto;

import java.math.BigDecimal;

public record ReportCompositionPointResponse(
        String id,
        String label,
        BigDecimal value
) {
}
