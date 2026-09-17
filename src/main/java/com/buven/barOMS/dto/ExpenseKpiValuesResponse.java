package com.buven.barOMS.dto;

import java.math.BigDecimal;

public record ExpenseKpiValuesResponse(
        BigDecimal expensesThisMonth,
        BigDecimal pendingApproval,
        Long pendingApprovalCount,
        BigDecimal paidExpenses,
        BigDecimal cashExpenses
) {
}
