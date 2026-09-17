package com.buven.barOMS.service;

import com.buven.barOMS.dto.DashboardActionRequiredResponse;
import com.buven.barOMS.dto.DashboardInventoryHealthResponse;
import com.buven.barOMS.dto.DashboardMetricPointResponse;
import com.buven.barOMS.dto.DashboardMetricsResponse;
import com.buven.barOMS.dto.DashboardRecentSaleResponse;
import com.buven.barOMS.dto.DashboardSummaryResponse;
import com.buven.barOMS.dto.DashboardTrendPointResponse;
import com.buven.barOMS.entity.ExpenseStatus;
import com.buven.barOMS.entity.ProcurementStatus;
import com.buven.barOMS.entity.SalesBatch;
import com.buven.barOMS.entity.StockItem;
import com.buven.barOMS.entity.StockMovementDirection;
import com.buven.barOMS.entity.StockMovementType;
import com.buven.barOMS.entity.StockStatus;
import com.buven.barOMS.repository.ExpenseRepository;
import com.buven.barOMS.repository.ProcurementOrderItemRepository;
import com.buven.barOMS.repository.ProcurementRepository;
import com.buven.barOMS.repository.SalesBatchItemRepository;
import com.buven.barOMS.repository.SalesBatchRepository;
import com.buven.barOMS.repository.StockItemRepository;
import com.buven.barOMS.repository.StockMovementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.TextStyle;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Locale;

@Service
public class DashboardService {
    private static final ZoneId BUSINESS_ZONE = ZoneId.of("Africa/Lagos");
    private static final BigDecimal ONE_HUNDRED = BigDecimal.valueOf(100);
    private static final List<ProcurementStatus> OPEN_PROCUREMENT_STATUSES = List.of(
            ProcurementStatus.PENDING_APPROVAL,
            ProcurementStatus.APPROVED,
            ProcurementStatus.PARTIALLY_RECEIVED
    );

    private final SalesBatchRepository salesBatchRepository;
    private final SalesBatchItemRepository salesBatchItemRepository;
    private final ExpenseRepository expenseRepository;
    private final ProcurementRepository procurementRepository;
    private final ProcurementOrderItemRepository procurementOrderItemRepository;
    private final StockItemRepository stockItemRepository;
    private final StockMovementRepository stockMovementRepository;

    public DashboardService(
            SalesBatchRepository salesBatchRepository,
            SalesBatchItemRepository salesBatchItemRepository,
            ExpenseRepository expenseRepository,
            ProcurementRepository procurementRepository,
            ProcurementOrderItemRepository procurementOrderItemRepository,
            StockItemRepository stockItemRepository,
            StockMovementRepository stockMovementRepository
    ) {
        this.salesBatchRepository = salesBatchRepository;
        this.salesBatchItemRepository = salesBatchItemRepository;
        this.expenseRepository = expenseRepository;
        this.procurementRepository = procurementRepository;
        this.procurementOrderItemRepository = procurementOrderItemRepository;
        this.stockItemRepository = stockItemRepository;
        this.stockMovementRepository = stockMovementRepository;
    }

    @Transactional(readOnly = true)
    public DashboardSummaryResponse getDashboardSummary(String period, LocalDate date) {
        String normalizedPeriod = normalizePeriod(period);
        LocalDate referenceDate = date == null ? LocalDate.now(BUSINESS_ZONE) : date;
        DateRange range = rangeForPeriod(normalizedPeriod, referenceDate);

        DashboardMetricsResponse metrics = metrics(range);

        return new DashboardSummaryResponse(
                metrics,
                revenueCostTrendData(normalizedPeriod, referenceDate),
                costBreakdown(metrics),
                inventoryMovementData(metrics),
                inventoryHealth(),
                actionRequired(),
                recentSales()
        );
    }

    private DashboardMetricsResponse metrics(DateRange range) {
        BigDecimal revenue = safeAmount(salesBatchRepository.sumTotalAmountBetween(range.start(), range.end()));
        BigDecimal salesCost = safeAmount(salesBatchItemRepository.sumEstimatedCostBetween(range.start(), range.end()));
        BigDecimal expenses = safeAmount(expenseRepository.sumAmountByStatusBetween(
                ExpenseStatus.PAID,
                range.start().toLocalDate(),
                range.end().toLocalDate()
        ));
        BigDecimal procurementPending = safeAmount(procurementOrderItemRepository.sumCostByStatusesBetween(
                range.start(),
                range.end(),
                OPEN_PROCUREMENT_STATUSES
        ));
        BigDecimal stockValue = stockValue();
        BigDecimal grossProfit = revenue.subtract(salesCost);
        BigDecimal netProfit = grossProfit.subtract(expenses);
        BigDecimal netMargin = percentage(netProfit, revenue);

        Long stockReceived = stockMovementRepository.sumQuantityByDirectionBetween(
                StockMovementDirection.IN,
                range.start(),
                range.end()
        );
        Long stockSold = stockMovementRepository.sumQuantityByTypeBetween(
                StockMovementType.SALE,
                range.start(),
                range.end()
        );
        Long stockAdjusted = stockMovementRepository.sumQuantityByTypeBetween(
                StockMovementType.ADJUSTMENT,
                range.start(),
                range.end()
        );

        return new DashboardMetricsResponse(
                revenue,
                salesCost,
                grossProfit,
                expenses,
                netProfit,
                netMargin,
                stockValue,
                procurementPending,
                safeLong(stockReceived),
                safeLong(stockSold),
                safeLong(stockAdjusted)
        );
    }

    private List<DashboardTrendPointResponse> revenueCostTrendData(String period, LocalDate referenceDate) {
        return switch (period) {
            case "week" -> weekTrend(referenceDate);
            case "month" -> monthTrend(referenceDate);
            case "custom" -> {
                DateRange range = dateRange(referenceDate, referenceDate.plusDays(1));
                yield List.of(trendPoint(referenceDate.toString(), range));
            }
            default -> {
                DateRange range = dateRange(referenceDate, referenceDate.plusDays(1));
                yield List.of(trendPoint("Today", range));
            }
        };
    }

    private List<DashboardTrendPointResponse> weekTrend(LocalDate referenceDate) {
        LocalDate weekStart = referenceDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

        return List.of(
                trendPoint("Mon", dateRange(weekStart, weekStart.plusDays(1))),
                trendPoint("Tue", dateRange(weekStart.plusDays(1), weekStart.plusDays(2))),
                trendPoint("Wed", dateRange(weekStart.plusDays(2), weekStart.plusDays(3))),
                trendPoint("Thu", dateRange(weekStart.plusDays(3), weekStart.plusDays(4))),
                trendPoint("Fri", dateRange(weekStart.plusDays(4), weekStart.plusDays(5))),
                trendPoint("Sat", dateRange(weekStart.plusDays(5), weekStart.plusDays(6))),
                trendPoint("Sun", dateRange(weekStart.plusDays(6), weekStart.plusWeeks(1)))
        );
    }

    private List<DashboardTrendPointResponse> monthTrend(LocalDate referenceDate) {
        YearMonth month = YearMonth.from(referenceDate);
        LocalDate monthStart = month.atDay(1);
        LocalDate monthEnd = month.plusMonths(1).atDay(1);
        LocalDate secondWeekStart = monthStart.plusWeeks(1).isAfter(monthEnd) ? monthEnd : monthStart.plusWeeks(1);
        LocalDate thirdWeekStart = monthStart.plusWeeks(2).isAfter(monthEnd) ? monthEnd : monthStart.plusWeeks(2);
        LocalDate fourthWeekStart = monthStart.plusWeeks(3).isAfter(monthEnd) ? monthEnd : monthStart.plusWeeks(3);

        return List.of(
                trendPoint("Week 1", dateRange(monthStart, secondWeekStart)),
                trendPoint("Week 2", dateRange(secondWeekStart, thirdWeekStart)),
                trendPoint("Week 3", dateRange(thirdWeekStart, fourthWeekStart)),
                trendPoint("Week 4", dateRange(fourthWeekStart, monthEnd))
        );
    }

    private DashboardTrendPointResponse trendPoint(String label, DateRange range) {
        return new DashboardTrendPointResponse(
                label,
                safeAmount(salesBatchRepository.sumTotalAmountBetween(range.start(), range.end())),
                safeAmount(salesBatchItemRepository.sumEstimatedCostBetween(range.start(), range.end()))
        );
    }

    private List<DashboardMetricPointResponse> costBreakdown(DashboardMetricsResponse metrics) {
        return List.of(
                new DashboardMetricPointResponse("Sales Cost", metrics.salesCost()),
                new DashboardMetricPointResponse("Expenses", metrics.expenses()),
                new DashboardMetricPointResponse("Procurement", metrics.procurementPending())
        );
    }

    private List<DashboardMetricPointResponse> inventoryMovementData(DashboardMetricsResponse metrics) {
        return List.of(
                new DashboardMetricPointResponse("Received", BigDecimal.valueOf(metrics.stockReceived())),
                new DashboardMetricPointResponse("Sold", BigDecimal.valueOf(metrics.stockSold())),
                new DashboardMetricPointResponse("Adjusted", BigDecimal.valueOf(metrics.stockAdjusted()))
        );
    }

    private DashboardInventoryHealthResponse inventoryHealth() {
        List<StockItem> stockItems = stockItemRepository.findAll();
        long totalStockItems = stockItems.size();
        long availableStockItems = stockItems.stream()
                .filter(item -> item.getStatus() == StockStatus.IN_STOCK)
                .count();
        long reorderRiskItems = stockItems.stream()
                .filter(item -> item.getStatus() == StockStatus.LOW || item.getStatus() == StockStatus.CRITICAL)
                .count();
        long receivedOrders = procurementRepository.countByStatus(ProcurementStatus.RECEIVED);
        long totalOrders = procurementRepository.count();

        return new DashboardInventoryHealthResponse(
                percentage(BigDecimal.valueOf(availableStockItems), BigDecimal.valueOf(totalStockItems)),
                percentage(BigDecimal.valueOf(reorderRiskItems), BigDecimal.valueOf(totalStockItems)),
                percentage(BigDecimal.valueOf(receivedOrders), BigDecimal.valueOf(totalOrders)),
                availableStockItems,
                totalStockItems,
                reorderRiskItems,
                receivedOrders,
                totalOrders
        );
    }

    private DashboardActionRequiredResponse actionRequired() {
        List<StockItem> stockItems = stockItemRepository.findAll();
        long criticalStockItems = stockItems.stream()
                .filter(item -> item.getStatus() == StockStatus.LOW || item.getStatus() == StockStatus.CRITICAL)
                .count();

        return new DashboardActionRequiredResponse(
                criticalStockItems,
                expenseRepository.countByStatus(ExpenseStatus.DRAFT),
                procurementRepository.countByStatus(ProcurementStatus.PENDING_APPROVAL)
        );
    }

    private List<DashboardRecentSaleResponse> recentSales() {
        return salesBatchRepository.findTop5ByOrderByCreatedAtDesc()
                .stream()
                .map(this::recentSale)
                .toList();
    }

    private DashboardRecentSaleResponse recentSale(SalesBatch batch) {
        return new DashboardRecentSaleResponse(
                batch.getBatchNumber(),
                batch.getOwnerId(),
                (long) batch.getItems().size(),
                batch.getCreatedAt(),
                batch.getTotalAmount(),
                batch.getStatus().name()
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
            case "week" -> {
                LocalDate start = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                yield dateRange(start, start.plusWeeks(1));
            }
            case "month" -> {
                YearMonth month = YearMonth.from(date);
                yield dateRange(month.atDay(1), month.plusMonths(1).atDay(1));
            }
            case "custom" -> dateRange(date, date.plusDays(1));
            default -> dateRange(date, date.plusDays(1));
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
            return "today";
        }

        String normalized = period.toLowerCase(Locale.ROOT);
        if (List.of("today", "week", "month", "custom").contains(normalized)) {
            return normalized;
        }

        return "today";
    }

    private BigDecimal percentage(BigDecimal amount, BigDecimal total) {
        if (total.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO.setScale(1, RoundingMode.HALF_UP);
        }

        return amount.multiply(ONE_HUNDRED)
                .divide(total, 1, RoundingMode.HALF_UP);
    }

    private BigDecimal safeAmount(BigDecimal amount) {
        return amount == null ? BigDecimal.ZERO : amount;
    }

    private long safeLong(Long value) {
        return value == null ? 0L : value;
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
