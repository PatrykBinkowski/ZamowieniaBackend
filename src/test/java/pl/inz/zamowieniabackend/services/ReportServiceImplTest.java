package pl.inz.zamowieniabackend.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.inz.zamowieniabackend.entities.OrderItem;
import pl.inz.zamowieniabackend.entities.OrderRecord;
import pl.inz.zamowieniabackend.entities.Product;
import pl.inz.zamowieniabackend.repositories.OrderRecordRepository;
import pl.inz.zamowieniabackend.repositories.ProductRepository;
import pl.inz.zamowieniabackend.summaries.*;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportServiceImplTest {

    @Mock
    private ProductRepository productRepository;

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
    void getSummary_ShouldReturnCorrectData() {
        ProductProfitSummary summary = new ProductProfitSummary(1L, "P1", 10.0, 100.0, 60.0, 40.0);
        when(orderRecordRepository.findProductProfitFromDeliveryDateBetween(any(), any()))
                .thenReturn(List.of(summary));
        when(orderRecordRepository.findConfirmedByDeliveryDateBetween(any(), any()))
                .thenReturn(List.of(new OrderRecord()));

        ReportSummaryDTO result = reportService.getSummary(from, to);

        assertEquals(0, BigDecimal.valueOf(100.0).compareTo(result.getTotalSales()));
        assertEquals(0, BigDecimal.valueOf(40.0).compareTo(result.getTotalProfit()));
        assertEquals(1, result.getOrderCount());
    }

    @Test
    void getSalesByDay_ShouldReturnSortedList() {
        Product p = new Product();
        p.setPurchasePrice(5.0);
        
        OrderItem item = new OrderItem();
        item.setPrice(10.0);
        item.setQuantity(2.0);
        item.setProduct(p);

        OrderRecord order = new OrderRecord();
        order.setDeliveryDate(Date.valueOf(to));
        order.setOrderItemList(List.of(item));

        when(orderRecordRepository.findConfirmedByDeliveryDateBetween(any(), any()))
                .thenReturn(List.of(order));

        List<DailySalesReportDTO> result = reportService.getSalesByDay(from, to);

        assertEquals(1, result.size());
        assertEquals(to, result.get(0).getDate());
        assertEquals(0, BigDecimal.valueOf(20.0).compareTo(result.get(0).getSales()));
        assertEquals(1, result.get(0).getOrderCount());
    }

    @Test
    void getProductProfitability_ShouldReturnMappedSummaries() {
        ProductProfitSummary summary = new ProductProfitSummary(1L, "P1", 10.0, 100.0, 60.0, 40.0);
        when(productRepository.findProductProfitFromDeliveryDateBetween(any(), any()))
                .thenReturn(List.of(summary));

        List<ProductProfitReportDTO> result = reportService.getProductProfitability(from, to);

        assertEquals(1, result.size());
        assertEquals(1, result.get(0).getProductId());
        assertEquals("P1", result.get(0).getProductName());
        assertEquals(0, BigDecimal.valueOf(40.0).compareTo(result.get(0).getProfit()));
    }
}
