package com.buven.barOMS.service;

import com.buven.barOMS.dto.SalesKpiResponse;
import com.buven.barOMS.dto.SalesPerformanceResponse;
import com.buven.barOMS.dto.SalesRevenueMixResponse;
import com.buven.barOMS.dto.SalesTrendPointResponse;
import com.buven.barOMS.entity.Category;
import com.buven.barOMS.repository.SalesBatchItemRepository;
import com.buven.barOMS.repository.SalesBatchRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Month;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.TextStyle;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
public class SalesPerformanceService {
    private static final ZoneId BUSINESS_ZONE = ZoneId.of("Africa/Lagos");
    private static final BigDecimal ONE_HUNDRED = BigDecimal.valueOf(100);
    private static final BigDecimal ONE_MILLION = BigDecimal.valueOf(1_000_000);

    private final SalesBatchRepository salesBatchRepository;
    private final SalesBatchItemRepository salesBatchItemRepository;

    public SalesPerformanceService(
            SalesBatchRepository salesBatchRepository,
            SalesBatchItemRepository salesBatchItemRepository
    ) {
        this.salesBatchRepository = salesBatchRepository;
        this.salesBatchItemRepository = salesBatchItemRepository;
    }

    @Transactional(readOnly = true)
    public SalesPerformanceResponse getSalesPerformance(String trendPeriod) {
        LocalDate today = LocalDate.now(BUSINESS_ZONE);
        DateRange monthRange = monthRange(today);
        DateRange previousMonthRange = previousMonthRange(today);
        DateRange weekRange = weekRange(today);
        DateRange previousWeekRange = previousWeekRange(today);
        DateRange previousDayRange = dayRange(today.minusDays(1));
        DateRange dayBeforePreviousRange = dayRange(today.minusDays(2));

        BigDecimal monthSales = sumSales(monthRange);
        BigDecimal previousMonthSales = sumSales(previousMonthRange);
        BigDecimal weekSales = sumSales(weekRange);
        BigDecimal previousWeekSales = sumSales(previousWeekRange);
        BigDecimal previousDaySales = sumSales(previousDayRange);
        BigDecimal dayBeforePreviousSales = sumSales(dayBeforePreviousRange);

        return new SalesPerformanceResponse(
                List.of(
                        kpi("salesThisMonth", "Sales This Month", monthSales, percentDetail(monthSales, previousMonthSales, "last month")),
                        kpi("salesThisWeek", "Sales This Week", weekSales, percentDetail(weekSales, previousWeekSales, "last week")),
                        kpi("previousDay", "Previous Day", previousDaySales, percentDetail(previousDaySales, dayBeforePreviousSales, "prior day"))
                ),
                trendData(normalizeTrendPeriod(trendPeriod), today),
                revenueMixData(monthRange)
        );
    }

    private SalesKpiResponse kpi(String key, String title, BigDecimal amount, String detail) {
        return new SalesKpiResponse(
                key,
                title,
                amount,
                detail,
                trendFromDetail(detail)
        );
    }

    private List<SalesTrendPointResponse> trendData(String trendPeriod, LocalDate today) {
        if ("4-weeks".equals(trendPeriod)) {
            return weeklyTrend(today);
        }

        if ("6-months".equals(trendPeriod)) {
            return monthlyTrend(today);
        }

        return dailyTrend(today);
    }

    private List<SalesTrendPointResponse> dailyTrend(LocalDate today) {
        List<TrendPoint> points = new ArrayList<>();

        for (int index = 6; index >= 0; index--) {
            LocalDate date = today.minusDays(index);
            points.add(new TrendPoint(
                    date.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH) + " " + date.getDayOfMonth(),
                    sumSales(dayRange(date))
            ));
        }

        return scaleTrendPoints(points);
    }

    private List<SalesTrendPointResponse> weeklyTrend(LocalDate today) {
        List<TrendPoint> points = new ArrayList<>();
        LocalDate currentWeekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

        for (int index = 3; index >= 0; index--) {
            LocalDate weekStart = currentWeekStart.minusWeeks(index);
            DateRange range = new DateRange(startOfDay(weekStart), startOfDay(weekStart.plusWeeks(1)));
            points.add(new TrendPoint(
                    "Week " + (4 - index),
                    sumSales(range)
            ));
        }

        return scaleTrendPoints(points);
    }

    private List<SalesTrendPointResponse> monthlyTrend(LocalDate today) {
        List<TrendPoint> points = new ArrayList<>();
        LocalDate currentMonthStart = today.withDayOfMonth(1);

        for (int index = 5; index >= 0; index--) {
            LocalDate monthStart = currentMonthStart.minusMonths(index);
            DateRange range = new DateRange(startOfDay(monthStart), startOfDay(monthStart.plusMonths(1)));
            Month month = monthStart.getMonth();
            points.add(new TrendPoint(
                    month.getDisplayName(TextStyle.SHORT, Locale.ENGLISH),
                    sumSales(range)
            ));
        }

        return scaleTrendPoints(points);
    }

    private List<SalesRevenueMixResponse> revenueMixData(DateRange range) {
        BigDecimal total = sumSales(range);

        return salesBatchItemRepository.sumRevenueByCategoryBetween(range.start(), range.end())
                .stream()
                .map(row -> revenueMix((Category) row[0], (BigDecimal) row[1], total))
                .sorted(Comparator.comparing(SalesRevenueMixResponse::amount).reversed())
                .toList();
    }

    private SalesRevenueMixResponse revenueMix(Category category, BigDecimal amount, BigDecimal total) {
        return new SalesRevenueMixResponse(
                idForCategory(category),
                category.getCategoryLabel(),
                percentage(amount, total),
                amount
        );
    }

    private BigDecimal sumSales(DateRange range) {
        BigDecimal total = salesBatchRepository.sumTotalAmountBetween(range.start(), range.end());

        return total == null ? BigDecimal.ZERO : total;
    }

    private DateRange dayRange(LocalDate date) {
        return new DateRange(startOfDay(date), startOfDay(date.plusDays(1)));
    }

    private DateRange weekRange(LocalDate today) {
        LocalDate start = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

        return new DateRange(startOfDay(start), startOfDay(start.plusWeeks(1)));
    }

    private DateRange previousWeekRange(LocalDate today) {
        LocalDate currentWeekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate previousWeekStart = currentWeekStart.minusWeeks(1);

        return new DateRange(startOfDay(previousWeekStart), startOfDay(currentWeekStart));
    }

    private DateRange monthRange(LocalDate today) {
        LocalDate start = today.withDayOfMonth(1);

        return new DateRange(startOfDay(start), startOfDay(start.plusMonths(1)));
    }

    private DateRange previousMonthRange(LocalDate today) {
        LocalDate currentMonthStart = today.withDayOfMonth(1);
        LocalDate previousMonthStart = currentMonthStart.minusMonths(1);

        return new DateRange(startOfDay(previousMonthStart), startOfDay(currentMonthStart));
    }

    private OffsetDateTime startOfDay(LocalDate date) {
        return date.atStartOfDay(BUSINESS_ZONE).toOffsetDateTime();
    }

    private String normalizeTrendPeriod(String trendPeriod) {
        if ("4-weeks".equalsIgnoreCase(trendPeriod) || "6-months".equalsIgnoreCase(trendPeriod)) {
            return trendPeriod.toLowerCase(Locale.ROOT);
        }

        return "7-days";
    }

    private String percentDetail(BigDecimal current, BigDecimal previous, String comparisonLabel) {
        BigDecimal change = percentageChange(current, previous);
        String sign = change.compareTo(BigDecimal.ZERO) >= 0 ? "+" : "";

        return sign + change.setScale(1, RoundingMode.HALF_UP) + "% vs " + comparisonLabel;
    }

    private BigDecimal percentageChange(BigDecimal current, BigDecimal previous) {
        if (previous.compareTo(BigDecimal.ZERO) == 0) {
            return current.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO : ONE_HUNDRED;
        }

        return current.subtract(previous)
                .multiply(ONE_HUNDRED)
                .divide(previous, 4, RoundingMode.HALF_UP);
    }

    private BigDecimal percentage(BigDecimal amount, BigDecimal total) {
        if (total.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO.setScale(1, RoundingMode.HALF_UP);
        }

        return amount.multiply(ONE_HUNDRED)
                .divide(total, 1, RoundingMode.HALF_UP);
    }

    private BigDecimal millions(BigDecimal value) {
        return value.divide(ONE_MILLION, 2, RoundingMode.HALF_UP);
    }

    private List<SalesTrendPointResponse> scaleTrendPoints(List<TrendPoint> points) {
        BigDecimal highestValue = points.stream()
                .map(TrendPoint::value)
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);
        boolean shouldUseMillions = highestValue.compareTo(ONE_MILLION) >= 0;

        return points.stream()
                .map(point -> new SalesTrendPointResponse(
                        point.label(),
                        shouldUseMillions ? millions(point.value()) : point.value()
                ))
                .toList();
    }

    private String trendFromDetail(String detail) {
        return detail.startsWith("-") ? "down" : "up";
    }

    private String idForCategory(Category category) {
        return category.name().toLowerCase(Locale.ROOT).replace('_', '-');
    }

    private record DateRange(OffsetDateTime start, OffsetDateTime end) {
    }

    private record TrendPoint(String label, BigDecimal value) {
    }
}
