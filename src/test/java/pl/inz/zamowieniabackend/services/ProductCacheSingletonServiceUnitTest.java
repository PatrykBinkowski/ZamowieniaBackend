package pl.inz.zamowieniabackend.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.inz.zamowieniabackend.entities.Product;
import pl.inz.zamowieniabackend.repositories.OrderRecordRepository;
import pl.inz.zamowieniabackend.repositories.ProductRepository;
import pl.inz.zamowieniabackend.requests.UpsertOrderItemRequest;
import pl.inz.zamowieniabackend.summaries.ProductQuantitySummary;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductCacheSingletonServiceUnitTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private OrderRecordRepository orderRecordRepository;

    @InjectMocks
    private ProductCacheSingletonService service;

    @BeforeEach
    void setUp() {
        service.getCache().clear();
        service.getCache().put(1L, BigDecimal.valueOf(10.0));
        service.getCache().put(2L, BigDecimal.valueOf(5.0));
    }

    @Test
    void check_shouldReturnTrueWhenStockSufficient() {
        UpsertOrderItemRequest item1 = new UpsertOrderItemRequest(null, BigDecimal.valueOf(10.0), BigDecimal.valueOf(100.0), 1L);

        assertTrue(service.check(List.of(item1)));
        assertEquals(0, BigDecimal.valueOf(10.0).compareTo(service.getCache().get(1L)));
    }

    @Test
    void check_shouldReturnFalseWhenStockInsufficient() {
        UpsertOrderItemRequest item1 = new UpsertOrderItemRequest(null, BigDecimal.valueOf(11.0), BigDecimal.valueOf(100.0), 1L);

        assertFalse(service.check(List.of(item1)));
    }

    @Test
    void check_shouldThrowExceptionForInvalidProductId() {
        UpsertOrderItemRequest item1 = new UpsertOrderItemRequest(null, BigDecimal.valueOf(1.0), BigDecimal.valueOf(10.0), 999L);

        Exception exception = assertThrows(IllegalArgumentException.class, () -> service.check(List.of(item1)));
        assertEquals("No such product: 999", exception.getMessage());
    }

    @Test
    void deduct_shouldSubtractQuantitiesWhenStockSufficient() {
        UpsertOrderItemRequest item1 = new UpsertOrderItemRequest(null, BigDecimal.valueOf(4.0), BigDecimal.valueOf(100.0), 1L);

        service.deduct(List.of(item1));

        assertEquals(0, BigDecimal.valueOf(6.0).compareTo(service.getCache().get(1L)));
    }

    @Test
    void deduct_shouldThrowExceptionWhenStockInsufficient() {
        UpsertOrderItemRequest item1 = new UpsertOrderItemRequest(null, BigDecimal.valueOf(20.0), BigDecimal.valueOf(100.0), 1L);

        assertThrows(IllegalArgumentException.class, () -> service.deduct(List.of(item1)));
    }

    @Test
    void checkAndDeduct_shouldReturnTrueWhenStockSufficient() {
        UpsertOrderItemRequest item1 = new UpsertOrderItemRequest(null, BigDecimal.valueOf(4.0), BigDecimal.valueOf(100.0), 1L);
        UpsertOrderItemRequest item2 = new UpsertOrderItemRequest(null, BigDecimal.valueOf(3.0), BigDecimal.valueOf(50.0), 2L);
        List<UpsertOrderItemRequest> items = List.of(item1, item2);

        boolean result = service.checkAndDeduct(items);

        assertTrue(result);
        assertEquals(0, BigDecimal.valueOf(6.0).compareTo(service.getCache().get(1L)));
        assertEquals(0, BigDecimal.valueOf(2.0).compareTo(service.getCache().get(2L)));
    }

    @Test
    void checkAndDeduct_shouldReturnFalseWhenStockInsufficient() {
        UpsertOrderItemRequest item1 = new UpsertOrderItemRequest(null, BigDecimal.valueOf(15.0), BigDecimal.valueOf(100.0), 1L);
        List<UpsertOrderItemRequest> items = List.of(item1);

        boolean result = service.checkAndDeduct(items);

        assertFalse(result);
        assertEquals(0, BigDecimal.valueOf(10.0).compareTo(service.getCache().get(1L)));
    }

    @Test
    void checkAndDeduct_shouldThrowExceptionForInvalidProductId() {
        UpsertOrderItemRequest item1 = new UpsertOrderItemRequest(null, BigDecimal.valueOf(1.0), BigDecimal.valueOf(10.0), 999L);
        List<UpsertOrderItemRequest> items = List.of(item1);

        Exception exception = assertThrows(IllegalArgumentException.class, () -> service.checkAndDeduct(items));

        assertEquals("No such product: 999", exception.getMessage());
    }

    @Test
    void restore_shouldAddBackQuantitiesAndInitializeMissingProduct() {
        UpsertOrderItemRequest existing = new UpsertOrderItemRequest(null, BigDecimal.valueOf(3.0), BigDecimal.valueOf(10.0), 1L);
        UpsertOrderItemRequest missing = new UpsertOrderItemRequest(null, BigDecimal.valueOf(7.0), BigDecimal.valueOf(10.0), 3L);

        service.restore(List.of(existing, missing));

        assertEquals(0, BigDecimal.valueOf(13.0).compareTo(service.getCache().get(1L)));
        assertEquals(0, BigDecimal.valueOf(7.0).compareTo(service.getCache().get(3L)));
    }

    @Test
    void forceRefresh_shouldRebuildCacheFromRepositories() {
        Product product = new Product();
        long productId = 1L;
        product.setId(productId);
        product.setInventoryQuantity(BigDecimal.valueOf(20.0));

        ProductQuantitySummary summary = new ProductQuantitySummary(productId, BigDecimal.valueOf(5.0));

        when(productRepository.findAll()).thenReturn(List.of(product));
        when(orderRecordRepository.findRecordItemsFromOpenAndConfirmedOrdersAsMap())
                .thenReturn(Map.of(productId, summary));

        service.forceRefresh();

        assertEquals(0, BigDecimal.valueOf(15.0).compareTo(service.getCache().get(productId)));
    }

    @Test
    void scheduledRefresh_shouldRebuildCacheFromRepositories() {
        Product product = new Product();
        long productId = 2L;
        product.setId(productId);
        product.setInventoryQuantity(BigDecimal.valueOf(12.0));

        when(productRepository.findAll()).thenReturn(List.of(product));
        when(orderRecordRepository.findRecordItemsFromOpenAndConfirmedOrdersAsMap()).thenReturn(Map.of());

        service.scheduledRefresh();

        assertNull(service.getCache().get(1L));
        assertEquals(0, BigDecimal.valueOf(12.0).compareTo(service.getCache().get(productId)));
    }
}
