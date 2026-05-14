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
        service.getCache().put(1L, 10.0);
        service.getCache().put(2L, 5.0);
    }

    @Test
    void checkAndDeduct_shouldReturnTrueWhenStockSufficient() {
        UpsertOrderItemRequest item1 = new UpsertOrderItemRequest(null, 4.0, 100.0, 1L);
        UpsertOrderItemRequest item2 = new UpsertOrderItemRequest(null, 3.0, 50.0, 2L);
        List<UpsertOrderItemRequest> items = List.of(item1, item2);

        boolean result = service.checkAndDeduct(items);

        assertTrue(result);
        assertEquals(6.0, service.getCache().get(1L));
        assertEquals(2.0, service.getCache().get(2L));
    }

    @Test
    void checkAndDeduct_shouldReturnFalseWhenStockInsufficient() {
        UpsertOrderItemRequest item1 = new UpsertOrderItemRequest(null, 15.0, 100.0, 1L);
        List<UpsertOrderItemRequest> items = List.of(item1);

        boolean result = service.checkAndDeduct(items);

        assertFalse(result);
        assertEquals(10.0, service.getCache().get(1L)); // Ensure state didn't change
    }

    @Test
    void checkAndDeduct_shouldThrowExceptionForInvalidProductId() {
        UpsertOrderItemRequest item1 = new UpsertOrderItemRequest(null, 1.0, 10.0, 999L);
        List<UpsertOrderItemRequest> items = List.of(item1);

        Exception exception = assertThrows(IllegalArgumentException.class, () -> service.checkAndDeduct(items));

        assertEquals("No such product: 999", exception.getMessage());
    }

    @Test
    void forceRefresh_shouldRebuildCacheFromRepositories() {
        Product product = new Product();
        long productId = 1L;
        product.setId(productId);
        product.setInventoryQuantity(20.0);

        ProductQuantitySummary summary = new ProductQuantitySummary(productId, 5.0);
        
        when(productRepository.findAll()).thenReturn(List.of(product));
        when(orderRecordRepository.findRecordItemsFromOpenAndConfirmedOrdersAsMap())
                .thenReturn(Map.of(productId, summary));

        service.forceRefresh();

        assertEquals(15.0, service.getCache().get(productId));
    }
}