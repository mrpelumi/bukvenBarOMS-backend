package com.buven.barOMS.dto;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

public record ProcurementResponse(
        String id,
        String ownerId,
        String purchaseNeed,
        String supplier,
        LocalDate expectedDelivery,
        String receivingLocation,
        List<ProcurementOrderItemResponse> items,
        String status,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
