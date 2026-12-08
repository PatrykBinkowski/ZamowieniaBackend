package pl.inz.zamowieniabackend.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.inz.zamowieniabackend.dtos.*;
import pl.inz.zamowieniabackend.entities.OrderRecord;
import pl.inz.zamowieniabackend.enums.OrderStatus;
import pl.inz.zamowieniabackend.repositories.OrderRecordRepository;
import pl.inz.zamowieniabackend.summaries.ProductProfitSummary;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private static final List<OrderStatus> SALES_STATUSES = List.of(OrderStatus.CONFIRMED, OrderStatus.DELIVERED);

    private final OrderRecordRepository orderRecordRepository;

    @Override
    public void validateDateRange(LocalDate dateFrom, LocalDate dateTo) {
        if (dateFrom != null && dateTo != null && dateFrom.isAfter(dateTo)) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }
    }

    @Override
    public ReportSummaryDTO getSummary(LocalDate dateFrom, LocalDate dateTo) {
        validateDateRange(dateFrom, dateTo);
        LocalDate from = resolveFrom(dateFrom, dateTo);
        LocalDate to = resolveTo(dateFrom, dateTo);

        List<OrderRecord> salesOrders = orderRecordRepository.findByStatusInAndDeliveryDateBetween(SALES_STATUSES, from, to);

        ReportSummaryDTO dto = new ReportSummaryDTO();
        dto.setDateFrom(from);
        dto.setDateTo(to);
        dto.setTotalSales(money(sumSales(salesOrders)));
        dto.setTotalProfit(money(sumProfit(salesOrders)));
        dto.setOrderCount(salesOrders.size());
        return dto;
    }

    @Override
    public List<DailySalesReportDTO> getSalesByDay(LocalDate dateFrom, LocalDate dateTo) {
        validateDateRange(dateFrom, dateTo);
        LocalDate from = resolveFrom(dateFrom, dateTo);
        LocalDate to = resolveTo(dateFrom, dateTo);

        return buildDailySeries(
                orderRecordRepository.findByStatusInAndDeliveryDateBetween(SALES_STATUSES, from, to),
                orderRecordRepository.findOpenByDeliveryDateBetween(from, to));
    }

    @Override
    public List<DailyProfitReportDTO> getProfitByDay(LocalDate dateFrom, LocalDate dateTo) {
        validateDateRange(dateFrom, dateTo);
        LocalDate from = resolveFrom(dateFrom, dateTo);
        LocalDate to = resolveTo(dateFrom, dateTo);

        List<OrderRecord> salesOrders = orderRecordRepository.findByStatusInAndDeliveryDateBetween(SALES_STATUSES, from, to);

        Map<LocalDate, BigDecimal> profitByDay = new TreeMap<>();
        for (OrderRecord order : salesOrders) {
            profitByDay.merge(order.getDeliveryDate(), orderProfit(order), BigDecimal::add);
        }

        return profitByDay.entrySet().stream()
                .map(entry -> {
                    DailyProfitReportDTO dto = new DailyProfitReportDTO();
                    dto.setDate(entry.getKey());
                    dto.setProfit(money(entry.getValue()));
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<ProductProfitReportDTO> getProductProfitability(LocalDate dateFrom, LocalDate dateTo) {
        validateDateRange(dateFrom, dateTo);
        LocalDate from = resolveFrom(dateFrom, dateTo);
        LocalDate to = resolveTo(dateFrom, dateTo);

        List<ProductProfitSummary> summaries =
                orderRecordRepository.findProductProfitByStatusInAndDeliveryDateBetween(SALES_STATUSES, from, to);

        return summaries.stream()
                .map(s -> {
                    ProductProfitReportDTO dto = new ProductProfitReportDTO();
                    dto.setProductId(s.productId().intValue());
                    dto.setProductName(s.productName());
                    dto.setQuantitySold(s.quantitySold().intValue());
                    dto.setRevenue(money(s.revenue()));
                    dto.setCost(money(s.cost()));
                    dto.setProfit(money(s.revenue().subtract(s.cost())));
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<ProductProfitReportDTO> getMostProfitableProducts(LocalDate dateFrom, LocalDate dateTo, int limit) {
        return getProductProfitability(dateFrom, dateTo).stream()
                .sorted(Comparator.comparing(ProductProfitReportDTO::getProfit).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProductProfitReportDTO> getLeastProfitableProducts(LocalDate dateFrom, LocalDate dateTo, int limit) {
        return getProductProfitability(dateFrom, dateTo).stream()
                .sorted(Comparator.comparing(ProductProfitReportDTO::getProfit))
                .limit(limit)
                .collect(Collectors.toList());
    }

    @Override
    public ReportDashboardDTO getDashboardReport(LocalDate dateFrom, LocalDate dateTo) {
        validateDateRange(dateFrom, dateTo);
        LocalDate from = resolveFrom(dateFrom, dateTo);
        LocalDate to = resolveTo(dateFrom, dateTo);

        List<OrderRecord> salesOrders = orderRecordRepository.findByStatusInAndDeliveryDateBetween(SALES_STATUSES, from, to);
        List<OrderRecord> open = orderRecordRepository.findOpenByDeliveryDateBetween(from, to);

        ReportDashboardDTO dashboard = new ReportDashboardDTO();
        dashboard.setDateFrom(from);
        dashboard.setDateTo(to);
        dashboard.setTotalSales(money(sumSales(salesOrders)));
        dashboard.setTotalProfit(money(sumProfit(salesOrders)));
        dashboard.setOrderCount(salesOrders.size());
        dashboard.setPendingSales(money(sumSales(open)));
        dashboard.setPendingOrderCount(open.size());
        dashboard.setSalesByDay(buildDailySeries(salesOrders, open));
        dashboard.setMostProfitableProducts(getMostProfitableProducts(from, to, 5));

        return dashboard;
    }

    private List<DailySalesReportDTO> buildDailySeries(List<OrderRecord> salesOrders, List<OrderRecord> open) {
        Map<LocalDate, DailySalesReportDTO> series = new TreeMap<>();

        for (OrderRecord order : salesOrders) {
            DailySalesReportDTO day = series.computeIfAbsent(order.getDeliveryDate(), this::emptyDay);
            day.setConfirmedSales(day.getConfirmedSales().add(orderSales(order)));
            day.setConfirmedOrderCount(day.getConfirmedOrderCount() + 1);
        }

        for (OrderRecord order : open) {
            DailySalesReportDTO day = series.computeIfAbsent(order.getDeliveryDate(), this::emptyDay);
            day.setPendingSales(day.getPendingSales().add(orderSales(order)));
            day.setPendingOrderCount(day.getPendingOrderCount() + 1);
        }

        return new ArrayList<>(series.values());
    }

    private DailySalesReportDTO emptyDay(LocalDate date) {
        DailySalesReportDTO dto = new DailySalesReportDTO();
        dto.setDate(date);
        dto.setConfirmedSales(money(BigDecimal.ZERO));
        dto.setPendingSales(money(BigDecimal.ZERO));
        return dto;
    }

    private BigDecimal orderSales(OrderRecord order) {
        return order.getOrderItemList().stream()
                .map(item -> item.getPrice().multiply(item.getQuantity()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal orderProfit(OrderRecord order) {
        return order.getOrderItemList().stream()
                .map(item -> item.getPrice().subtract(item.getProduct().getPurchasePrice())
                        .multiply(item.getQuantity()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal sumSales(List<OrderRecord> orders) {
        return orders.stream().map(this::orderSales).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal sumProfit(List<OrderRecord> orders) {
        return orders.stream().map(this::orderProfit).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private LocalDate resolveFrom(LocalDate dateFrom, LocalDate dateTo) {
        if (dateFrom != null) {
            return dateFrom;
        }
        if (dateTo == null) {
            return LocalDate.now().withDayOfMonth(1);
        }
        return LocalDate.of(1970, 1, 1);
    }

    private LocalDate resolveTo(LocalDate dateFrom, LocalDate dateTo) {
        if (dateTo != null) {
            return dateTo;
        }
        if (dateFrom == null) {
            return LocalDate.now();
        }
        return LocalDate.now().plusYears(100);
    }

    private BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}
