package com.buven.barOMS.service;

import com.buven.barOMS.dto.ReportChartPointResponse;
import com.buven.barOMS.dto.ReportCompositionPointResponse;
import com.buven.barOMS.dto.ReportMetricsResponse;
import com.buven.barOMS.dto.ReportSummaryResponse;
import com.buven.barOMS.entity.ExpenseStatus;
import com.buven.barOMS.entity.ProcurementStatus;
import com.buven.barOMS.entity.StockItem;
import com.buven.barOMS.repository.ExpenseRepository;
import com.buven.barOMS.repository.ProcurementOrderItemRepository;
import com.buven.barOMS.repository.SalesBatchItemRepository;
import com.buven.barOMS.repository.SalesBatchRepository;
import com.buven.barOMS.repository.StockItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Locale;

@Service
public class ReportsService {
    private static final ZoneId BUSINESS_ZONE = ZoneId.of("Africa/Lagos");
    private static final BigDecimal ONE_HUNDRED = BigDecimal.valueOf(100);
    private static final List<ProcurementStatus> EXCLUDED_PROCUREMENT_STATUSES = List.of(
            ProcurementStatus.DECLINED,
            ProcurementStatus.CANCELLED
    );

    private final SalesBatchRepository salesBatchRepository;
    private final SalesBatchItemRepository salesBatchItemRepository;
    private final ExpenseRepository expenseRepository;
    private final ProcurementOrderItemRepository procurementOrderItemRepository;
    private final StockItemRepository stockItemRepository;

    public ReportsService(
            SalesBatchRepository salesBatchRepository,
            SalesBatchItemRepository salesBatchItemRepository,
            ExpenseRepository expenseRepository,
            ProcurementOrderItemRepository procurementOrderItemRepository,
            StockItemRepository stockItemRepository
    ) {
        this.salesBatchRepository = salesBatchRepository;
        this.salesBatchItemRepository = salesBatchItemRepository;
        this.expenseRepository = expenseRepository;
        this.procurementOrderItemRepository = procurementOrderItemRepository;
        this.stockItemRepository = stockItemRepository;
    }

    @Transactional(readOnly = true)
    public ReportSummaryResponse getReportSummary(String period, LocalDate date) {
        LocalDate referenceDate = date == null ? LocalDate.now(BUSINESS_ZONE) : date;
        DateRange range = rangeForPeriod(normalizePeriod(period), referenceDate);

        BigDecimal revenue = safeAmount(salesBatchRepository.sumTotalAmountBetween(range.start(), range.end()));
        BigDecimal salesCost = safeAmount(salesBatchItemRepository.sumEstimatedCostBetween(range.start(), range.end()));
        BigDecimal expensesCost = safeAmount(expenseRepository.sumAmountByStatusBetween(
                ExpenseStatus.PAID,
                range.start().toLocalDate(),
                range.end().toLocalDate()
        ));
        BigDecimal procurementCost = safeAmount(procurementOrderItemRepository.sumCostBetweenExcludingStatuses(
                range.start(),
                range.end(),
                EXCLUDED_PROCUREMENT_STATUSES
        ));
        BigDecimal stockValue = stockValue();
        BigDecimal grossProfit = revenue.subtract(salesCost);
        BigDecimal netProfit = grossProfit.subtract(expensesCost);
        BigDecimal grossMargin = percentage(grossProfit, revenue);
        BigDecimal netMargin = percentage(netProfit, revenue);

        ReportMetricsResponse metrics = new ReportMetricsResponse(
                revenue,
                salesCost,
                expensesCost,
                procurementCost,
                stockValue,
                grossProfit,
                netProfit,
                grossMargin,
                netMargin
        );

        return new ReportSummaryResponse(
                metrics,
                revenueCostData(revenue, salesCost, expensesCost, netProfit),
                costBreakdown(procurementCost, salesCost, expensesCost),
                healthData(grossMargin, netMargin, stockValue, procurementCost)
        );
    }

    private List<ReportChartPointResponse> revenueCostData(
            BigDecimal revenue,
            BigDecimal salesCost,
            BigDecimal expensesCost,
            BigDecimal netProfit
    ) {
        return List.of(
                new ReportChartPointResponse("Revenue", revenue),
                new ReportChartPointResponse("Sales Cost", salesCost),
                new ReportChartPointResponse("Expenses", expensesCost),
                new ReportChartPointResponse("Profit", netProfit.max(BigDecimal.ZERO))
        );
    }

    private List<ReportCompositionPointResponse> costBreakdown(
            BigDecimal procurementCost,
            BigDecimal salesCost,
            BigDecimal expensesCost
    ) {
        return List.of(
                new ReportCompositionPointResponse("procurement", "Procurement Cost", procurementCost),
                new ReportCompositionPointResponse("salesCost", "Sales Cost", salesCost),
                new ReportCompositionPointResponse("expenses", "Expenses Cost", expensesCost)
        );
    }

    private List<ReportChartPointResponse> healthData(
            BigDecimal grossMargin,
            BigDecimal netMargin,
            BigDecimal stockValue,
            BigDecimal procurementCost
    ) {
        return List.of(
                new ReportChartPointResponse("Gross Margin", clampPercentage(grossMargin)),
                new ReportChartPointResponse("Net Margin", clampPercentage(netMargin.abs())),
                new ReportChartPointResponse("Stock Coverage", clampPercentage(percentage(stockValue, procurementCost)))
        );
    }

    private BigDecimal stockValue() {
        return stockItemRepository.findAll()
                .stream()
                .map(this::stockValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal stockValue(StockItem item) {
        return unitCost(item).multiply(BigDecimal.valueOf(safeLong(item.getOnHand())));
    }

    private BigDecimal unitCost(StockItem item) {
        if (isPositive(item.getAverageUnitCost())) {
            return item.getAverageUnitCost();
        }
        if (isPositive(item.getLastUnitCost())) {
            return item.getLastUnitCost();
        }
        if (item.getProduct() != null && item.getProduct().getCostPrice() != null) {
            return item.getProduct().getCostPrice();
        }
        return BigDecimal.ZERO;
    }

    private DateRange rangeForPeriod(String period, LocalDate date) {
        return switch (period) {
            case "date" -> dateRange(date, date.plusDays(1));
            case "week" -> {
                LocalDate start = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                yield dateRange(start, start.plusWeeks(1));
            }
            case "six-months" -> {
                YearMonth currentMonth = YearMonth.from(date);
                yield dateRange(currentMonth.minusMonths(5).atDay(1), currentMonth.plusMonths(1).atDay(1));
            }
            case "year" -> dateRange(LocalDate.of(date.getYear(), 1, 1), LocalDate.of(date.getYear() + 1, 1, 1));
            default -> {
                YearMonth currentMonth = YearMonth.from(date);
                yield dateRange(currentMonth.atDay(1), currentMonth.plusMonths(1).atDay(1));
            }
        };
    }

    private DateRange dateRange(LocalDate start, LocalDate end) {
        return new DateRange(
                start.atStartOfDay(BUSINESS_ZONE).toOffsetDateTime(),
                end.atStartOfDay(BUSINESS_ZONE).toOffsetDateTime()
        );
    }

    private String normalizePeriod(String period) {
        if (period == null || period.isBlank()) {
            return "month";
        }

        String normalized = period.toLowerCase(Locale.ROOT);
        if (List.of("month", "six-months", "date", "year", "week").contains(normalized)) {
            return normalized;
        }

        return "month";
    }

    private BigDecimal percentage(BigDecimal amount, BigDecimal total) {
        if (total.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO.setScale(1, RoundingMode.HALF_UP);
        }

        return amount.multiply(ONE_HUNDRED)
                .divide(total, 1, RoundingMode.HALF_UP);
    }

    private BigDecimal clampPercentage(BigDecimal value) {
        return value.max(BigDecimal.ZERO).min(ONE_HUNDRED);
    }

    private BigDecimal safeAmount(BigDecimal amount) {
        return amount == null ? BigDecimal.ZERO : amount;
    }

    private long safeLong(Integer value) {
        return value == null ? 0L : value.longValue();
    }

    private boolean isPositive(BigDecimal value) {
        return value != null && value.compareTo(BigDecimal.ZERO) > 0;
    }

    private record DateRange(OffsetDateTime start, OffsetDateTime end) {
    }
}
