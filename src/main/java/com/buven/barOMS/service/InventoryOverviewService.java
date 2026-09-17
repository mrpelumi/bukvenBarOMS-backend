package com.buven.barOMS.service;

import com.buven.barOMS.dto.InventoryChartPointResponse;
import com.buven.barOMS.dto.InventoryKpiValuesResponse;
import com.buven.barOMS.dto.InventoryOverviewResponse;
import com.buven.barOMS.entity.StockItem;
import com.buven.barOMS.entity.StockMovementDirection;
import com.buven.barOMS.entity.StockStatus;
import com.buven.barOMS.repository.StockItemRepository;
import com.buven.barOMS.repository.StockMovementRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

@Service
public class InventoryOverviewService {
    private static final ZoneId BUSINESS_ZONE = ZoneId.of("Africa/Lagos");

    private final StockItemRepository stockItemRepository;
    private final StockMovementRepository stockMovementRepository;

    public InventoryOverviewService(
            StockItemRepository stockItemRepository,
            StockMovementRepository stockMovementRepository
    ) {
        this.stockItemRepository = stockItemRepository;
        this.stockMovementRepository = stockMovementRepository;
    }

    @Transactional(readOnly = true)
    public InventoryOverviewResponse getInventoryOverview(String movementPeriod) {
        LocalDate today = LocalDate.now(BUSINESS_ZONE);
        DateRange monthRange = monthRange(today);
        DateRange chartRange = chartRange(today, movementPeriod);

        return new InventoryOverviewResponse(
                buildKpis(monthRange),
                buildStockMovementData(today, movementPeriod),
                buildTopMovingProductData(chartRange)
        );
    }

    private InventoryKpiValuesResponse buildKpis(DateRange monthRange) {
        List<StockItem> stockItems = stockItemRepository.findAll();

        BigDecimal stockValue = stockItems.stream()
                .map(this::stockValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long unitsOnHand = stockItems.stream()
                .mapToLong(item -> safeLong(item.getOnHand()))
                .sum();

        long lowStock = stockItems.stream()
                .filter(item -> item.getStatus() == StockStatus.LOW || item.getStatus() == StockStatus.CRITICAL)
                .count();

        long outOfStock = stockItems.stream()
                .filter(item -> item.getStatus() == StockStatus.OUT_OF_STOCK)
                .count();

        Long stockReceived = stockMovementRepository.sumQuantityByDirectionBetween(
                StockMovementDirection.IN,
                monthRange.start(),
                monthRange.end()
        );

        Long stockIssued = stockMovementRepository.sumQuantityByDirectionBetween(
                StockMovementDirection.OUT,
                monthRange.start(),
                monthRange.end()
        );

        return new InventoryKpiValuesResponse(
                stockValue,
                unitsOnHand,
                lowStock,
                outOfStock,
                safeLong(stockReceived),
                safeLong(stockIssued)
        );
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

    private boolean isPositive(BigDecimal value) {
        return value != null && value.compareTo(BigDecimal.ZERO) > 0;
    }

    private List<InventoryChartPointResponse> buildStockMovementData(LocalDate today, String movementPeriod) {
        if ("4-weeks".equalsIgnoreCase(movementPeriod)) {
            return weeklyMovementData(today);
        }
        if ("6-months".equalsIgnoreCase(movementPeriod)) {
            return monthlyMovementData(today);
        }
        return dailyMovementData(today);
    }

    private List<InventoryChartPointResponse> dailyMovementData(LocalDate today) {
        List<InventoryChartPointResponse> data = new ArrayList<>();
        LocalDate startDay = today.minusDays(6);

        for (int index = 0; index < 7; index++) {
            LocalDate day = startDay.plusDays(index);
            DateRange range = dayRange(day);
            data.add(new InventoryChartPointResponse(
                    day.getDayOfWeek().toString().substring(0, 3),
                    safeLong(stockMovementRepository.sumQuantityBetween(range.start(), range.end()))
            ));
        }

        return data;
    }

    private List<InventoryChartPointResponse> weeklyMovementData(LocalDate today) {
        List<InventoryChartPointResponse> data = new ArrayList<>();
        LocalDate currentWeekStart = today.with(DayOfWeek.MONDAY);

        for (int index = 3; index >= 0; index--) {
            LocalDate weekStart = currentWeekStart.minusWeeks(index);
            DateRange range = dateRange(weekStart, weekStart.plusWeeks(1));
            data.add(new InventoryChartPointResponse(
                    "W" + (4 - index),
                    safeLong(stockMovementRepository.sumQuantityBetween(range.start(), range.end()))
            ));
        }

        return data;
    }

    private List<InventoryChartPointResponse> monthlyMovementData(LocalDate today) {
        List<InventoryChartPointResponse> data = new ArrayList<>();
        YearMonth currentMonth = YearMonth.from(today);

        for (int index = 5; index >= 0; index--) {
            YearMonth month = currentMonth.minusMonths(index);
            DateRange range = monthRange(month.atDay(1));
            data.add(new InventoryChartPointResponse(
                    month.getMonth().toString().substring(0, 3),
                    safeLong(stockMovementRepository.sumQuantityBetween(range.start(), range.end()))
            ));
        }

        return data;
    }

    private List<InventoryChartPointResponse> buildTopMovingProductData(DateRange range) {
        return stockMovementRepository.sumQuantityByProductBetween(
                        range.start(),
                        range.end(),
                        PageRequest.of(0, 5)
                )
                .stream()
                .map(row -> new InventoryChartPointResponse(
                        String.valueOf(row[0]),
                        safeLong((Number) row[1])
                ))
                .toList();
    }

    private DateRange chartRange(LocalDate today, String movementPeriod) {
        if ("4-weeks".equalsIgnoreCase(movementPeriod)) {
            LocalDate currentWeekStart = today.with(DayOfWeek.MONDAY);
            return dateRange(currentWeekStart.minusWeeks(3), currentWeekStart.plusWeeks(1));
        }
        if ("6-months".equalsIgnoreCase(movementPeriod)) {
            YearMonth currentMonth = YearMonth.from(today);
            return dateRange(currentMonth.minusMonths(5).atDay(1), currentMonth.plusMonths(1).atDay(1));
        }
        return dateRange(today.minusDays(6), today.plusDays(1));
    }

    private DateRange monthRange(LocalDate date) {
        YearMonth month = YearMonth.from(date);
        return dateRange(month.atDay(1), month.plusMonths(1).atDay(1));
    }

    private DateRange dayRange(LocalDate date) {
        return dateRange(date, date.plusDays(1));
    }

    private DateRange dateRange(LocalDate start, LocalDate end) {
        return new DateRange(
                start.atStartOfDay(BUSINESS_ZONE).toOffsetDateTime(),
                end.atTime(LocalTime.MIDNIGHT).atZone(BUSINESS_ZONE).toOffsetDateTime()
        );
    }

    private long safeLong(Integer value) {
        return value == null ? 0L : value.longValue();
    }

    private long safeLong(Long value) {
        return value == null ? 0L : value;
    }

    private long safeLong(Number value) {
        return value == null ? 0L : value.longValue();
    }

    private record DateRange(OffsetDateTime start, OffsetDateTime end) {
    }
}
