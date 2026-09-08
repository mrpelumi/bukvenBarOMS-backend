package com.buven.barOMS.dto;

import java.math.BigDecimal;

public record ProcurementOrderItemResponse(
        String productSku,
        Integer quantity,
        BigDecimal unitCost
) {
}
