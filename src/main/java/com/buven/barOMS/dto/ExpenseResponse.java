package com.buven.barOMS.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

public record ExpenseResponse(
        String id,
        String expenseNumber,
        String ownerId,
        String category,
        LocalDate expenseDate,
        String requester,
        BigDecimal amount,
        String description,
        String status,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
