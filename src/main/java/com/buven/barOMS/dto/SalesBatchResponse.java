package com.buven.barOMS.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record SalesBatchResponse(
        String id,
        String batchNumber,
        String ownerId,
        String status,
        String location,
        List<SalesBatchItemResponse> items,
        List<SalesBatchPaymentResponse> payments,
        BigDecimal totalAmount,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
