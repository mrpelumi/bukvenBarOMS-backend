package com.buven.barOMS.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record DashboardRecentSaleResponse(
        String batchNumber,
        String ownerId,
        Long itemCount,
        OffsetDateTime createdAt,
        BigDecimal totalAmount,
        String status
) {
}
