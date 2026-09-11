package com.buven.barOMS.dto;

import java.math.BigDecimal;

public record SalesBatchItemResponse(
        String id,
        String productSku,
        String productName,
        Integer quantity,
        BigDecimal unitPrice,
        BigDecimal lineTotal
) {
}
