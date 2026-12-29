package pl.inz.zamowieniabackend.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.inz.zamowieniabackend.entities.OrderItem;
import pl.inz.zamowieniabackend.entities.OrderRecord;
import pl.inz.zamowieniabackend.entities.Product;
import pl.inz.zamowieniabackend.enums.OrderStatus;
import pl.inz.zamowieniabackend.repositories.OrderItemRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderItemServiceUnitTest {

    @Mock
    private OrderItemRepository orderItemRepository;

    @Mock
    private ProductCacheSingletonService productCacheSingletonService;

    @InjectMocks
    private OrderItemService orderItemService;

    private OrderItem buildItem(Long itemId, Long productId, BigDecimal qty, BigDecimal price, OrderStatus status) {
        Product product = new Product();
        product.setId(productId);

        OrderItem item = new OrderItem();
        item.setId(itemId);
        item.setProduct(product);
        item.setQuantity(qty);
        item.setPrice(price);

        if (status != null) {
            OrderRecord orderRecord = new OrderRecord();
            orderRecord.setStatus(status);
            item.setOrderRecord(orderRecord);
        }
        return item;
    }

    @Test
    void getAll_ShouldReturnAllItems() {
        OrderItem item = buildItem(1L, 10L, BigDecimal.TWO, BigDecimal.TEN, OrderStatus.OPEN);
        when(orderItemRepository.findAll()).thenReturn(List.of(item));

        List<OrderItem> result = orderItemService.getAll();

        assertEquals(1, result.size());
        assertSame(item, result.getFirst());
        verify(orderItemRepository).findAll();
    }

    @Test
    void getById_ShouldReturnItem_WhenFound() {
        OrderItem item = buildItem(1L, 10L, BigDecimal.TWO, BigDecimal.TEN, OrderStatus.OPEN);
        when(orderItemRepository.findById(1L)).thenReturn(Optional.of(item));

        Optional<OrderItem> result = orderItemService.getById(1L);

        assertTrue(result.isPresent());
        assertSame(item, result.get());
    }

    @Test
    void getById_ShouldReturnEmpty_WhenMissing() {
        when(orderItemRepository.findById(99L)).thenReturn(Optional.empty());

        assertTrue(orderItemService.getById(99L).isEmpty());
    }

    @Test
    void delete_ShouldReturnFalse_WhenItemDoesNotExist() {
        when(orderItemRepository.findById(99L)).thenReturn(Optional.empty());

        boolean deleted = orderItemService.delete(99L);

        assertFalse(deleted);
        verify(orderItemRepository, never()).delete(any());
        verifyNoInteractions(productCacheSingletonService);
    }

    @Test
    void delete_ShouldRestoreCacheAndDelete_WhenOrderIsOpen() {
        OrderItem item = buildItem(1L, 10L, new BigDecimal("3.00"), new BigDecimal("12.00"), OrderStatus.OPEN);
        when(orderItemRepository.findById(1L)).thenReturn(Optional.of(item));

        boolean deleted = orderItemService.delete(1L);

        assertTrue(deleted);
        verify(productCacheSingletonService).restore(argThat(list ->
                list.size() == 1
                        && list.getFirst().getOrderItemId().equals(1L)
                        && list.getFirst().getProductId().equals(10L)
                        && list.getFirst().getQuantity().compareTo(new BigDecimal("3.00")) == 0
                        && list.getFirst().getPrice().compareTo(new BigDecimal("12.00")) == 0
        ));
        verify(orderItemRepository).delete(item);
    }

    @Test
    void delete_ShouldRestoreCacheAndDelete_WhenOrderIsConfirmed() {
        OrderItem item = buildItem(2L, 20L, new BigDecimal("4.00"), new BigDecimal("15.00"), OrderStatus.CONFIRMED);
        when(orderItemRepository.findById(2L)).thenReturn(Optional.of(item));

        boolean deleted = orderItemService.delete(2L);

        assertTrue(deleted);
        verify(productCacheSingletonService).restore(argThat(list ->
                list.size() == 1
                        && list.getFirst().getProductId().equals(20L)
                        && list.getFirst().getQuantity().compareTo(new BigDecimal("4.00")) == 0
        ));
        verify(orderItemRepository).delete(item);
    }

    @Test
    void delete_ShouldDeleteWithoutRestoringCache_WhenOrderIsCancelled() {
        OrderItem item = buildItem(3L, 30L, new BigDecimal("2.00"), new BigDecimal("5.00"), OrderStatus.CANCELLED);
        when(orderItemRepository.findById(3L)).thenReturn(Optional.of(item));

        boolean deleted = orderItemService.delete(3L);

        assertTrue(deleted);
        verifyNoInteractions(productCacheSingletonService);
        verify(orderItemRepository).delete(item);
    }

    @Test
    void delete_ShouldDeleteWithoutRestoringCache_WhenOrderIsDelivered() {
        OrderItem item = buildItem(4L, 40L, new BigDecimal("2.00"), new BigDecimal("5.00"), OrderStatus.DELIVERED);
        when(orderItemRepository.findById(4L)).thenReturn(Optional.of(item));

        boolean deleted = orderItemService.delete(4L);

        assertTrue(deleted);
        verifyNoInteractions(productCacheSingletonService);
        verify(orderItemRepository).delete(item);
    }

    @Test
    void delete_ShouldDeleteWithoutRestoringCache_WhenOrderRecordIsNull() {
        OrderItem item = buildItem(5L, 50L, new BigDecimal("2.00"), new BigDecimal("5.00"), null);
        when(orderItemRepository.findById(5L)).thenReturn(Optional.of(item));

        boolean deleted = orderItemService.delete(5L);

        assertTrue(deleted);
        verifyNoInteractions(productCacheSingletonService);
        verify(orderItemRepository).delete(item);
    }
}
