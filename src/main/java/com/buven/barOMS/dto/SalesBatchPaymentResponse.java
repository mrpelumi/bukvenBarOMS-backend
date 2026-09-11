package com.buven.barOMS.dto;

import java.math.BigDecimal;

public record SalesBatchPaymentResponse(
        String id,
        String method,
        BigDecimal amount
) {
}
