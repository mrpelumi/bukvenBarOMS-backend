package com.buven.barOMS.service;

import com.buven.barOMS.dto.ExpenseKpiValuesResponse;
import com.buven.barOMS.entity.ExpenseStatus;
import com.buven.barOMS.repository.ExpenseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;

@Service
public class ExpenseKpiService {
    private static final ZoneId BUSINESS_ZONE = ZoneId.of("Africa/Lagos");

    private final ExpenseRepository expenseRepository;

    public ExpenseKpiService(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    @Transactional(readOnly = true)
    public ExpenseKpiValuesResponse getExpenseKpis() {
        YearMonth currentMonth = YearMonth.from(LocalDate.now(BUSINESS_ZONE));
        LocalDate start = currentMonth.atDay(1);
        LocalDate end = currentMonth.plusMonths(1).atDay(1);
        BigDecimal paidExpenses = safeAmount(expenseRepository.sumAmountByStatusBetween(ExpenseStatus.PAID, start, end));

        return new ExpenseKpiValuesResponse(
                paidExpenses,
                safeAmount(expenseRepository.sumAmountByStatusBetween(ExpenseStatus.DRAFT, start, end)),
                safeCount(expenseRepository.countByStatusBetween(ExpenseStatus.DRAFT, start, end)),
                paidExpenses,
                BigDecimal.ZERO
        );
    }

    private BigDecimal safeAmount(BigDecimal amount) {
        return amount == null ? BigDecimal.ZERO : amount;
    }

    private Long safeCount(Long count) {
        return count == null ? 0L : count;
    }
}
