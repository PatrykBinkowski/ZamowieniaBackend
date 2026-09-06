package pl.inz.zamowieniabackend.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.annotation.Transactional;
import pl.inz.zamowieniabackend.entities.Client;
import pl.inz.zamowieniabackend.entities.OrderItem;
import pl.inz.zamowieniabackend.entities.OrderRecord;
import pl.inz.zamowieniabackend.exceptions.ExceededQuantityException;
import pl.inz.zamowieniabackend.repositories.ClientRepository;
import pl.inz.zamowieniabackend.repositories.OrderItemRepository;
import pl.inz.zamowieniabackend.repositories.OrderRecordRepository;
import pl.inz.zamowieniabackend.repositories.ProductRepository;
import pl.inz.zamowieniabackend.requests.UpsertOrderItemRequest;
import pl.inz.zamowieniabackend.requests.UpsertOrderRecordRequest;

import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderRecordServiceUnitTest {

    @InjectMocks
    private OrderRecordService orderRecordService;

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private OrderRecordRepository orderRecordRepository;

    @Mock
    private OrderItemRepository orderItemRepository;

    @Mock
    private ProductCacheSingletonService productCacheSingletonService;

    @Test
    @Transactional
    void testConcurrentOrders_bothShouldSucceed() throws InterruptedException {
        Client client = new Client();
        client.setId(1L);
        UpsertOrderItemRequest item = new UpsertOrderItemRequest(null, 5.0, 100.0, 101L);
        UpsertOrderRecordRequest orderRequest = new UpsertOrderRecordRequest(Date.valueOf(LocalDate.now().plusDays(3)), 1L, List.of(item));

        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(productRepository.countByIdIn(any())).thenReturn(1L);
        when(productCacheSingletonService.checkAndDeduct(any())).thenReturn(true);
        when(orderRecordRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        ExecutorService executor = Executors.newFixedThreadPool(2);
        AtomicReference<OrderRecord> orderRecord1 = new AtomicReference<>();
        AtomicReference<OrderRecord> orderRecord2 = new AtomicReference<>();

        executor.execute(() -> {
            try {
                orderRecord1.set(orderRecordService.createOrderRecord(orderRequest));
            } catch (Exception e) {
                fail(e.getMessage());
            }
        });

        executor.execute(() -> {
            try {
                orderRecord2.set(orderRecordService.createOrderRecord(orderRequest));
            } catch (Exception e) {
                fail(e.getMessage());
            }
        });

        executor.shutdown();
        executor.awaitTermination(5, java.util.concurrent.TimeUnit.SECONDS);
        System.out.println(orderRecord1.get().toString());
        System.out.println(orderRecord2.get().toString());

        assertNotNull(orderRecord1.get(), "First order record should be created");
        assertNotNull(orderRecord2.get(), "Second order record should be created");
        verify(productCacheSingletonService, times(2)).checkAndDeduct(any());
    }

    @Test
    @Transactional
    void testConcurrentOrders_oneShouldFail_dueToInsufficientInventory() throws InterruptedException {
        Client client = new Client();
        client.setId(1L);
        UpsertOrderItemRequest item = new UpsertOrderItemRequest(null, 5.0, 100.0, 101L);
        UpsertOrderRecordRequest orderRequest = new UpsertOrderRecordRequest(Date.valueOf(LocalDate.now().plusDays(3)), 1L, List.of(item));

        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(productRepository.countByIdIn(any())).thenReturn(1L);
        
        java.util.concurrent.CountDownLatch latch = new java.util.concurrent.CountDownLatch(1);

        when(productCacheSingletonService.checkAndDeduct(any()))
                .thenAnswer(invocation -> {
                    latch.countDown();
                    return true;
                })
                .thenReturn(false);
        when(orderRecordRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        ExecutorService executor = Executors.newFixedThreadPool(2);
        AtomicReference<OrderRecord> successfulOrder = new AtomicReference<>();
        AtomicReference<Exception> failedException = new AtomicReference<>();

        executor.execute(() -> {
            try {
                successfulOrder.set(orderRecordService.createOrderRecord(orderRequest));
            } catch (Exception e) {
                // If it fails, we record it
                failedException.set(e);
            }
        });

        executor.execute(() -> {
            try {
                latch.await();
                orderRecordService.createOrderRecord(orderRequest);
            } catch (Exception e) {
                failedException.set(e);
            }
        });

        executor.shutdown();
        executor.awaitTermination(5, java.util.concurrent.TimeUnit.SECONDS);

        assertTrue(successfulOrder.get() != null || failedException.get() != null);
        assertNotNull(failedException.get(), "At least one attempt should fail");
        assertTrue(failedException.get() instanceof ExceededQuantityException);
        assertEquals("Not enough inventory.", failedException.get().getMessage());
        verify(productCacheSingletonService, times(2)).checkAndDeduct(any());
    }

    @Test
    @Transactional
    void testUpdateOrder_shouldSucceed() throws ExceededQuantityException {
        Long orderId = 1L;
        Client client = new Client();
        client.setId(1L);

        OrderItem existingItem = new OrderItem();
        existingItem.setId(10L);
        existingItem.setQuantity(5.0);
        existingItem.setPrice(100.0);

        OrderRecord orderRecord = new OrderRecord();
        orderRecord.setId(orderId);
        orderRecord.setClient(client);
        orderRecord.setOrderItemList(new ArrayList<>(List.of(existingItem)));

        UpsertOrderItemRequest updatedItemRequest = new UpsertOrderItemRequest(10L, 8.0, 110.0, 101L);
        UpsertOrderRecordRequest updateRequest = new UpsertOrderRecordRequest(Date.valueOf(LocalDate.now().plusDays(5)), 1L, List.of(updatedItemRequest));

        when(orderRecordRepository.findOrderRecordWithItemsById(orderId)).thenReturn(Optional.of(orderRecord));
        when(productCacheSingletonService.checkAndDeduct(any())).thenReturn(true);
        when(orderRecordRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        OrderRecord updatedOrder = orderRecordService.updateOrderRecord(orderId, updateRequest);

        assertNotNull(updatedOrder);
        assertEquals(1, updatedOrder.getOrderItemList().size());
        assertEquals(8.0, updatedOrder.getOrderItemList().get(0).getQuantity());
        assertEquals(110.0, updatedOrder.getOrderItemList().get(0).getPrice());
        verify(productCacheSingletonService).checkAndDeduct(argThat(list -> {
            return list.size() == 1 && list.get(0).getQuantity() == 3.0;
        }));
    }

    @Test
    @Transactional
    void testUpdateOrder_shouldFail_dueToInsufficientInventory() {
        Long orderId = 1L;
        Client client = new Client();
        client.setId(1L);

        OrderItem existingItem = new OrderItem();
        existingItem.setId(10L);
        existingItem.setQuantity(5.0);
        existingItem.setPrice(100.0);

        OrderRecord orderRecord = new OrderRecord();
        orderRecord.setId(orderId);
        orderRecord.setClient(client);
        orderRecord.setOrderItemList(new ArrayList<>(List.of(existingItem)));

        UpsertOrderItemRequest updatedItemRequest = new UpsertOrderItemRequest(10L, 15.0, 110.0, 101L);
        UpsertOrderRecordRequest updateRequest = new UpsertOrderRecordRequest(Date.valueOf(LocalDate.now().plusDays(5)), 1L, List.of(updatedItemRequest));

        when(orderRecordRepository.findOrderRecordWithItemsById(orderId)).thenReturn(Optional.of(orderRecord));
        when(productCacheSingletonService.checkAndDeduct(any())).thenReturn(false);

        ExceededQuantityException exception = assertThrows(ExceededQuantityException.class, () -> {
            orderRecordService.updateOrderRecord(orderId, updateRequest);
        });

        assertEquals("Not enough inventory.", exception.getMessage());
        verify(productCacheSingletonService).checkAndDeduct(any());
    }

    @Test
    @Transactional
    void testConcurrentUpdateOrders_bothShouldSucceed() throws InterruptedException {
        Long orderId = 1L;
        Client client = new Client();
        client.setId(1L);

        OrderItem existingItem = new OrderItem();
        existingItem.setId(10L);
        existingItem.setQuantity(5.0);
        existingItem.setPrice(100.0);

        OrderRecord orderRecord = new OrderRecord();
        orderRecord.setId(orderId);
        orderRecord.setClient(client);
        orderRecord.setOrderItemList(new ArrayList<>(List.of(existingItem)));

        UpsertOrderItemRequest updatedItemRequest = new UpsertOrderItemRequest(10L, 8.0, 110.0, 101L);
        UpsertOrderRecordRequest updateRequest = new UpsertOrderRecordRequest(Date.valueOf(LocalDate.now().plusDays(5)), 1L, List.of(updatedItemRequest));

        when(orderRecordRepository.findOrderRecordWithItemsById(orderId)).thenReturn(Optional.of(orderRecord));
        when(productCacheSingletonService.checkAndDeduct(any())).thenReturn(true);
        when(orderRecordRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        ExecutorService executor = Executors.newFixedThreadPool(2);
        AtomicReference<OrderRecord> updatedOrder1 = new AtomicReference<>();
        AtomicReference<OrderRecord> updatedOrder2 = new AtomicReference<>();

        executor.execute(() -> {
            try {
                updatedOrder1.set(orderRecordService.updateOrderRecord(orderId, updateRequest));
            } catch (Exception e) {
                fail(e.getMessage());
            }
        });

        executor.execute(() -> {
            try {
                updatedOrder2.set(orderRecordService.updateOrderRecord(orderId, updateRequest));
            } catch (Exception e) {
                fail(e.getMessage());
            }
        });

        executor.shutdown();
        executor.awaitTermination(5, java.util.concurrent.TimeUnit.SECONDS);

        assertNotNull(updatedOrder1.get());
        assertNotNull(updatedOrder2.get());
        verify(productCacheSingletonService, times(2)).checkAndDeduct(any());
    }

    @Test
    @Transactional
    void testConcurrentUpdateOrders_oneShouldFail_dueToInsufficientInventory() throws InterruptedException {
        Long orderId = 1L;
        Client client = new Client();
        client.setId(1L);

        OrderItem existingItem = new OrderItem();
        existingItem.setId(10L);
        existingItem.setQuantity(5.0);
        existingItem.setPrice(100.0);

        OrderRecord orderRecord = new OrderRecord();
        orderRecord.setId(orderId);
        orderRecord.setClient(client);
        orderRecord.setOrderItemList(new ArrayList<>(List.of(existingItem)));

        UpsertOrderItemRequest updatedItemRequest = new UpsertOrderItemRequest(10L, 15.0, 110.0, 101L);
        UpsertOrderRecordRequest updateRequest = new UpsertOrderRecordRequest(Date.valueOf(LocalDate.now().plusDays(5)), 1L, List.of(updatedItemRequest));

        when(orderRecordRepository.findOrderRecordWithItemsById(orderId)).thenReturn(Optional.of(orderRecord));
        
        java.util.concurrent.CountDownLatch latch = new java.util.concurrent.CountDownLatch(1);

        when(productCacheSingletonService.checkAndDeduct(any()))
                .thenAnswer(invocation -> {
                    latch.countDown();
                    return true;
                })
                .thenReturn(false);

        when(orderRecordRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        ExecutorService executor = Executors.newFixedThreadPool(2);
        AtomicReference<OrderRecord> successfulUpdate = new AtomicReference<>();
        AtomicReference<Exception> failedException = new AtomicReference<>();

        executor.execute(() -> {
            try {
                successfulUpdate.set(orderRecordService.updateOrderRecord(orderId, updateRequest));
            } catch (Exception e) {
                failedException.set(e);
            }
        });

        executor.execute(() -> {
            try {
                latch.await();
                orderRecordService.updateOrderRecord(orderId, updateRequest);
            } catch (Exception e) {
                failedException.set(e);
            }
        });

        executor.shutdown();
        executor.awaitTermination(5, java.util.concurrent.TimeUnit.SECONDS);

        assertTrue(successfulUpdate.get() != null || failedException.get() != null);
        assertNotNull(failedException.get(), "At least one update attempt should fail");
        assertTrue(failedException.get() instanceof ExceededQuantityException);
        assertEquals("Not enough inventory.", failedException.get().getMessage());
        verify(productCacheSingletonService, times(2)).checkAndDeduct(any());
    }
}