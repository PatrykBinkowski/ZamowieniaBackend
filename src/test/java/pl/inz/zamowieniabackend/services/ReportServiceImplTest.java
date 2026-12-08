package pl.inz.zamowieniabackend.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.inz.zamowieniabackend.dtos.DailyProfitReportDTO;
import pl.inz.zamowieniabackend.dtos.DailySalesReportDTO;
import pl.inz.zamowieniabackend.dtos.ProductProfitReportDTO;
import pl.inz.zamowieniabackend.dtos.ReportDashboardDTO;
import pl.inz.zamowieniabackend.dtos.ReportSummaryDTO;
import pl.inz.zamowieniabackend.entities.OrderItem;
import pl.inz.zamowieniabackend.entities.OrderRecord;
import pl.inz.zamowieniabackend.entities.Product;
import pl.inz.zamowieniabackend.enums.OrderStatus;
import pl.inz.zamowieniabackend.repositories.OrderRecordRepository;
import pl.inz.zamowieniabackend.summaries.ProductProfitSummary;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportServiceImplTest {

    @Mock
    private OrderRecordRepository orderRecordRepository;

    @InjectMocks
    private ReportServiceImpl reportService;

    private LocalDate from;
    private LocalDate to;

    @BeforeEach
    void setUp() {
        from = LocalDate.now().minusDays(7);
        to = LocalDate.now();
    }

    @Test
    void validateDateRange_ShouldThrowException_WhenFromAfterTo() {
        assertThrows(IllegalArgumentException.class, () -> reportService.validateDateRange(to, from));
    }

    @Test
    void validateDateRange_ShouldNotThrow_WhenValid() {
        assertDoesNotThrow(() -> reportService.validateDateRange(from, to));
        assertDoesNotThrow(() -> reportService.validateDateRange(null, to));
        assertDoesNotThrow(() -> reportService.validateDateRange(from, null));
    }

    @Test
    void getSummary_ShouldCountConfirmedAndDeliveredAsSales() {
        OrderRecord confirmedOrder = createOrder(OrderStatus.CONFIRMED, from, "10.00", "6.00", "2");
        OrderRecord deliveredOrder = createOrder(OrderStatus.DELIVERED, to, "15.00", "10.00", "4");

        when(orderRecordRepository.findByStatusInAndDeliveryDateBetween(
                argThat(this::containsConfirmedAndDelivered), eq(from), eq(to)))
                .thenReturn(List.of(confirmedOrder, deliveredOrder));

        ReportSummaryDTO result = reportService.getSummary(from, to);

        assertEquals(0, new BigDecimal("80.00").compareTo(result.getTotalSales()));
        assertEquals(0, new BigDecimal("28.00").compareTo(result.getTotalProfit()));
        assertEquals(2, result.getOrderCount());
    }

    @Test
    void getSalesByDay_ShouldIncludeConfirmedAndDeliveredInConfirmedSales() {
        OrderRecord confirmedOrder = createOrder(OrderStatus.CONFIRMED, from, "10.00", "5.00", "2");
        OrderRecord deliveredOrder = createOrder(OrderStatus.DELIVERED, to, "15.00", "10.00", "3");
        OrderRecord openOrder = createOrder(OrderStatus.OPEN, to, "12.00", "8.00", "1");

        when(orderRecordRepository.findByStatusInAndDeliveryDateBetween(
                argThat(this::containsConfirmedAndDelivered), eq(from), eq(to)))
                .thenReturn(List.of(confirmedOrder, deliveredOrder));
        when(orderRecordRepository.findOpenByDeliveryDateBetween(from, to))
                .thenReturn(List.of(openOrder));

        List<DailySalesReportDTO> result = reportService.getSalesByDay(from, to);

        assertEquals(2, result.size());

        assertEquals(from, result.getFirst().getDate());
        assertEquals(0, new BigDecimal("20.00").compareTo(result.getFirst().getConfirmedSales()));
        assertEquals(1, result.getFirst().getConfirmedOrderCount());
        assertEquals(0, BigDecimal.ZERO.compareTo(result.getFirst().getPendingSales()));
        assertEquals(0, result.getFirst().getPendingOrderCount());

        assertEquals(to, result.get(1).getDate());
        assertEquals(0, new BigDecimal("45.00").compareTo(result.get(1).getConfirmedSales()));
        assertEquals(1, result.get(1).getConfirmedOrderCount());
        assertEquals(0, new BigDecimal("12.00").compareTo(result.get(1).getPendingSales()));
        assertEquals(1, result.get(1).getPendingOrderCount());
    }

    @Test
    void getProfitByDay_ShouldIncludeConfirmedAndDeliveredOrders() {
        OrderRecord confirmedOrder = createOrder(OrderStatus.CONFIRMED, to, "10.00", "5.00", "2");
        OrderRecord deliveredOrder = createOrder(OrderStatus.DELIVERED, to, "20.00", "12.00", "3");

        when(orderRecordRepository.findByStatusInAndDeliveryDateBetween(
                argThat(this::containsConfirmedAndDelivered), eq(from), eq(to)))
                .thenReturn(List.of(confirmedOrder, deliveredOrder));

        List<DailyProfitReportDTO> result = reportService.getProfitByDay(from, to);

        assertEquals(1, result.size());
        assertEquals(to, result.getFirst().getDate());
        assertEquals(0, new BigDecimal("34.00").compareTo(result.getFirst().getProfit()));
    }

    @Test
    void getProductProfitability_ShouldQueryConfirmedAndDeliveredOrders() {
        ProductProfitSummary summary = new ProductProfitSummary(
                1L, "P1", new BigDecimal("10"), new BigDecimal("100.00"), new BigDecimal("60.00"));

        when(orderRecordRepository.findProductProfitByStatusInAndDeliveryDateBetween(
                argThat(this::containsConfirmedAndDelivered), eq(from), eq(to)))
                .thenReturn(List.of(summary));

        List<ProductProfitReportDTO> result = reportService.getProductProfitability(from, to);

        assertEquals(1, result.size());
        assertEquals(1, result.getFirst().getProductId());
        assertEquals("P1", result.getFirst().getProductName());
        assertEquals(10, result.getFirst().getQuantitySold());
        assertEquals(0, new BigDecimal("40.00").compareTo(result.getFirst().getProfit()));
    }

    @Test
    void getMostProfitableProducts_ShouldSortDescendingAndLimit() {
        ProductProfitSummary low = new ProductProfitSummary(1L, "Low", new BigDecimal("2"), new BigDecimal("20.00"), new BigDecimal("15.00"));
        ProductProfitSummary high = new ProductProfitSummary(2L, "High", new BigDecimal("5"), new BigDecimal("100.00"), new BigDecimal("40.00"));
        ProductProfitSummary mid = new ProductProfitSummary(3L, "Mid", new BigDecimal("3"), new BigDecimal("60.00"), new BigDecimal("35.00"));

        when(orderRecordRepository.findProductProfitByStatusInAndDeliveryDateBetween(
                argThat(this::containsConfirmedAndDelivered), eq(from), eq(to)))
                .thenReturn(List.of(low, high, mid));

        List<ProductProfitReportDTO> result = reportService.getMostProfitableProducts(from, to, 2);

        assertEquals(2, result.size());
        assertEquals("High", result.getFirst().getProductName());
        assertEquals("Mid", result.get(1).getProductName());
    }

    @Test
    void getLeastProfitableProducts_ShouldSortAscendingAndLimit() {
        ProductProfitSummary low = new ProductProfitSummary(1L, "Low", new BigDecimal("2"), new BigDecimal("20.00"), new BigDecimal("15.00"));
        ProductProfitSummary high = new ProductProfitSummary(2L, "High", new BigDecimal("5"), new BigDecimal("100.00"), new BigDecimal("40.00"));
        ProductProfitSummary mid = new ProductProfitSummary(3L, "Mid", new BigDecimal("3"), new BigDecimal("60.00"), new BigDecimal("35.00"));

        when(orderRecordRepository.findProductProfitByStatusInAndDeliveryDateBetween(
                argThat(this::containsConfirmedAndDelivered), eq(from), eq(to)))
                .thenReturn(List.of(high, low, mid));

        List<ProductProfitReportDTO> result = reportService.getLeastProfitableProducts(from, to, 2);

        assertEquals(2, result.size());
        assertEquals("Low", result.getFirst().getProductName());
        assertEquals("Mid", result.get(1).getProductName());
    }

    @Test
    void getDashboardReport_ShouldCountConfirmedAndDeliveredAsSales() {
        OrderRecord confirmedOrder = createOrder(OrderStatus.CONFIRMED, from, "10.00", "6.00", "2");
        OrderRecord deliveredOrder = createOrder(OrderStatus.DELIVERED, to, "25.00", "15.00", "2");
        OrderRecord openOrder = createOrder(OrderStatus.OPEN, to, "10.00", "5.00", "1");
        ProductProfitSummary summary = new ProductProfitSummary(
                1L, "P1", new BigDecimal("4"), new BigDecimal("70.00"), new BigDecimal("42.00"));

        when(orderRecordRepository.findByStatusInAndDeliveryDateBetween(
                argThat(this::containsConfirmedAndDelivered), eq(from), eq(to)))
                .thenReturn(List.of(confirmedOrder, deliveredOrder));
        when(orderRecordRepository.findOpenByDeliveryDateBetween(from, to))
                .thenReturn(List.of(openOrder));
        when(orderRecordRepository.findProductProfitByStatusInAndDeliveryDateBetween(
                argThat(this::containsConfirmedAndDelivered), eq(from), eq(to)))
                .thenReturn(List.of(summary));

        ReportDashboardDTO result = reportService.getDashboardReport(from, to);

        assertEquals(0, new BigDecimal("70.00").compareTo(result.getTotalSales()));
        assertEquals(0, new BigDecimal("28.00").compareTo(result.getTotalProfit()));
        assertEquals(2, result.getOrderCount());
        assertEquals(0, new BigDecimal("10.00").compareTo(result.getPendingSales()));
        assertEquals(1, result.getPendingOrderCount());
        assertEquals(2, result.getSalesByDay().size());
        assertEquals(1, result.getMostProfitableProducts().size());
        assertEquals(0, new BigDecimal("28.00").compareTo(result.getMostProfitableProducts().getFirst().getProfit()));
    }

    private boolean containsConfirmedAndDelivered(Collection<OrderStatus> statuses) {
        return statuses != null
                && statuses.size() == 2
                && statuses.contains(OrderStatus.CONFIRMED)
                && statuses.contains(OrderStatus.DELIVERED);
    }

    private OrderRecord createOrder(OrderStatus status, LocalDate deliveryDate,
                                  String price, String purchasePrice, String quantity) {
        Product product = new Product();
        product.setPurchasePrice(new BigDecimal(purchasePrice));

        OrderItem item = new OrderItem();
        item.setPrice(new BigDecimal(price));
        item.setQuantity(new BigDecimal(quantity));
        item.setProduct(product);

        OrderRecord order = new OrderRecord();
        order.setStatus(status);
        order.setDeliveryDate(deliveryDate);
        order.setOrderItemList(List.of(item));
        return order;
    }
}
