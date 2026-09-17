package com.buven.barOMS.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record StockItemResponse(
        String id,
        String ownerId,
        String name,
        String sku,
        String category,
        String location,
        Integer onHand,
        Integer reserved,
        Integer available,
        Integer reorder,
        String status,
        BigDecimal averageUnitCost,
        BigDecimal lastUnitCost,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
