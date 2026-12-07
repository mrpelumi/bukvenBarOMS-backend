package com.buven.barOMS.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record ProductResponse(
        String id,
        Boolean active,
        String productImageUrl,
        String ownerId,
        String name,
        String sku,
        String description,
        String categoryId,
        String category,
        String categoryColor,
        String brand,
        String unitOfPrice,
        BigDecimal costPrice,
        BigDecimal sellingPrice,
        Integer minStockLevel,
        Integer reorderLevel,
        Integer maxStockLevel,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
