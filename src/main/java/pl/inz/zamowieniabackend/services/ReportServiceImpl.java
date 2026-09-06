package pl.inz.zamowieniabackend.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.inz.zamowieniabackend.entities.OrderItem;
import pl.inz.zamowieniabackend.entities.OrderRecord;
import pl.inz.zamowieniabackend.repositories.OrderRecordRepository;
import pl.inz.zamowieniabackend.repositories.ProductRepository;
import pl.inz.zamowieniabackend.summaries.*;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final ProductRepository productRepository;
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
        Date sqlFrom = dateFrom != null ? Date.valueOf(dateFrom) : Date.valueOf(LocalDate.of(1970, 1, 1));
        Date sqlTo = dateTo != null ? Date.valueOf(dateTo) : Date.valueOf(LocalDate.now().plusYears(100));

        List<ProductProfitSummary> summaries = orderRecordRepository.findProductProfitFromDeliveryDateBetween(sqlFrom, sqlTo);

        double totalRevenue = summaries.stream().mapToDouble(ProductProfitSummary::revenue).sum();
        double totalProfit = summaries.stream().mapToDouble(ProductProfitSummary::profit).sum();

        List<OrderRecord> orders = orderRecordRepository.findConfirmedByDeliveryDateBetween(sqlFrom, sqlTo);
        int orderCount = orders.size();

        ReportSummaryDTO dto = new ReportSummaryDTO();
        dto.setDateFrom(dateFrom != null ? Date.from(dateFrom.atStartOfDay(ZoneId.systemDefault()).toInstant()) : null);
        dto.setDateTo(dateTo != null ? Date.from(dateTo.atStartOfDay(ZoneId.systemDefault()).toInstant()) : null);
        dto.setTotalSales(BigDecimal.valueOf(totalRevenue));
        dto.setTotalProfit(BigDecimal.valueOf(totalProfit));
        dto.setOrderCount(orderCount);

        return dto;
    }

    @Override
    public List<DailySalesReportDTO> getSalesByDay(LocalDate dateFrom, LocalDate dateTo) {
        validateDateRange(dateFrom, dateTo);
        Date sqlFrom = dateFrom != null ? Date.valueOf(dateFrom) : Date.valueOf(LocalDate.of(1970, 1, 1));
        Date sqlTo = dateTo != null ? Date.valueOf(dateTo) : Date.valueOf(LocalDate.now().plusYears(100));

        List<OrderRecord> orders = orderRecordRepository.findConfirmedByDeliveryDateBetween(sqlFrom, sqlTo);

        Map<LocalDate, Double> salesByDay = orders.stream()
                .collect(Collectors.groupingBy(
                        order -> order.getDeliveryDate().toLocalDate(),
                        Collectors.summingDouble(order -> order.getOrderItemList().stream()
                                .mapToDouble(item -> item.getPrice() * item.getQuantity()).sum())
                ));

        Map<LocalDate, Long> orderCountByDay = orders.stream()
                .collect(Collectors.groupingBy(
                        order -> order.getDeliveryDate().toLocalDate(),
                        Collectors.counting()
                ));

        return salesByDay.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> {
                    DailySalesReportDTO dto = new DailySalesReportDTO();
                    dto.setDate(entry.getKey());
                    dto.setSales(BigDecimal.valueOf(entry.getValue()));
                    dto.setOrderCount(orderCountByDay.getOrDefault(entry.getKey(), 0L).intValue());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<DailyProfitReportDTO> getProfitByDay(LocalDate dateFrom, LocalDate dateTo) {
        validateDateRange(dateFrom, dateTo);
        Date sqlFrom = dateFrom != null ? Date.valueOf(dateFrom) : Date.valueOf(LocalDate.of(1970, 1, 1));
        Date sqlTo = dateTo != null ? Date.valueOf(dateTo) : Date.valueOf(LocalDate.now().plusYears(100));

        List<OrderRecord> orders = orderRecordRepository.findConfirmedByDeliveryDateBetween(sqlFrom, sqlTo);

        Map<LocalDate, Double> profitByDay = orders.stream()
                .collect(Collectors.groupingBy(
                        order -> order.getDeliveryDate().toLocalDate(),
                        Collectors.summingDouble(order -> order.getOrderItemList().stream()
                                .mapToDouble(item -> (item.getPrice() - item.getProduct().getPurchasePrice()) * item.getQuantity()).sum())
                ));

        return profitByDay.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> {
                    DailyProfitReportDTO dto = new DailyProfitReportDTO();
                    dto.setDate(entry.getKey());
                    dto.setProfit(BigDecimal.valueOf(entry.getValue()));
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<ProductProfitReportDTO> getProductProfitability(LocalDate dateFrom, LocalDate dateTo) {
        validateDateRange(dateFrom, dateTo);
        Date sqlFrom = dateFrom != null ? Date.valueOf(dateFrom) : Date.valueOf(LocalDate.of(1970, 1, 1));
        Date sqlTo = dateTo != null ? Date.valueOf(dateTo) : Date.valueOf(LocalDate.now().plusYears(100));

        List<ProductProfitSummary> summaries = productRepository.findProductProfitFromDeliveryDateBetween(sqlFrom, sqlTo);

        return summaries.stream()
                .map(s -> {
                    ProductProfitReportDTO dto = new ProductProfitReportDTO();
                    dto.setProductId(s.productId().intValue());
                    dto.setProductName(s.productName());
                    dto.setQuantitySold(s.quantitySold().intValue());
                    dto.setRevenue(BigDecimal.valueOf(s.revenue()));
                    dto.setCost(BigDecimal.valueOf(s.cost()));
                    dto.setProfit(BigDecimal.valueOf(s.profit()));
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
        ReportSummaryDTO summary = getSummary(dateFrom, dateTo);
        List<DailySalesReportDTO> salesByDay = getSalesByDay(dateFrom, dateTo);
        List<ProductProfitReportDTO> mostProfitable = getMostProfitableProducts(dateFrom, dateTo, 5);

        ReportDashboardDTO dashboard = new ReportDashboardDTO();
        dashboard.setDateFrom(summary.getDateFrom());
        dashboard.setDateTo(summary.getDateTo());
        dashboard.setTotalSales(summary.getTotalSales());
        dashboard.setTotalProfit(summary.getTotalProfit());
        dashboard.setOrderCount(summary.getOrderCount());
        dashboard.setSalesByDay(salesByDay);
        dashboard.setMostProfitableProducts(mostProfitable);

        return dashboard;
    }
}
