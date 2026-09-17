package com.buven.barOMS.dto;

public record DashboardActionRequiredResponse(
        Long criticalStockItems,
        Long pendingExpenseApprovals,
        Long pendingProcurementOrders
) {
}
