package pl.inz.zamowieniabackend.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.annotation.Transactional;
import pl.inz.zamowieniabackend.dtos.ClientOrdersDTO;
import pl.inz.zamowieniabackend.dtos.OrderRecordDTO;
import pl.inz.zamowieniabackend.entities.Client;
import pl.inz.zamowieniabackend.entities.OrderItem;
import pl.inz.zamowieniabackend.entities.OrderRecord;
import pl.inz.zamowieniabackend.entities.Product;
import pl.inz.zamowieniabackend.enums.OrderStatus;
import pl.inz.zamowieniabackend.exceptions.ExceededQuantityException;
import pl.inz.zamowieniabackend.repositories.ClientRepository;
import pl.inz.zamowieniabackend.repositories.OrderRecordRepository;
import pl.inz.zamowieniabackend.repositories.ProductRepository;
import pl.inz.zamowieniabackend.requests.UpsertOrderItemRequest;
import pl.inz.zamowieniabackend.requests.UpsertOrderRecordRequest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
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
    private ProductCacheSingletonService productCacheSingletonService;

    @Test
    @Transactional
    void testConcurrentOrders_bothShouldSucceed() throws InterruptedException {
        Client client = new Client();
        client.setId(1L);
        UpsertOrderItemRequest item = new UpsertOrderItemRequest(null, BigDecimal.valueOf(5.0), BigDecimal.valueOf(100.0), 101L);
        UpsertOrderRecordRequest orderRequest = new UpsertOrderRecordRequest(LocalDate.now().plusDays(3), 1L, List.of(item));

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
        UpsertOrderItemRequest item = new UpsertOrderItemRequest(null, BigDecimal.valueOf(5.0), BigDecimal.valueOf(100.0), 101L);
        UpsertOrderRecordRequest orderRequest = new UpsertOrderRecordRequest(LocalDate.now().plusDays(3), 1L, List.of(item));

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
        existingItem.setQuantity(BigDecimal.valueOf(5.0));
        existingItem.setPrice(BigDecimal.valueOf(100.0));

        OrderRecord orderRecord = new OrderRecord();
        orderRecord.setId(orderId);
        orderRecord.setClient(client);
        orderRecord.setOrderItemList(new ArrayList<>(List.of(existingItem)));

        UpsertOrderItemRequest updatedItemRequest = new UpsertOrderItemRequest(10L, BigDecimal.valueOf(8.0), BigDecimal.valueOf(110.0), 101L);
        UpsertOrderRecordRequest updateRequest = new UpsertOrderRecordRequest(LocalDate.now().plusDays(5), 1L, List.of(updatedItemRequest));

        when(orderRecordRepository.findOrderRecordWithItemsAndClientById(orderId)).thenReturn(Optional.of(orderRecord));
        when(productCacheSingletonService.checkAndDeduct(any())).thenReturn(true);
        when(orderRecordRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        OrderRecord updatedOrder = orderRecordService.updateOrderRecord(orderId, updateRequest);

        assertNotNull(updatedOrder);
        assertEquals(1, updatedOrder.getOrderItemList().size());
        assertEquals(0, BigDecimal.valueOf(8.0).compareTo(updatedOrder.getOrderItemList().getFirst().getQuantity()));
        assertEquals(0, BigDecimal.valueOf(110.0).compareTo(updatedOrder.getOrderItemList().getFirst().getPrice()));
        verify(productCacheSingletonService).checkAndDeduct(argThat(list -> {
            return list.size() == 1 && list.getFirst().getQuantity().compareTo(BigDecimal.valueOf(3.0)) == 0;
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
        existingItem.setQuantity(BigDecimal.valueOf(5.0));
        existingItem.setPrice(BigDecimal.valueOf(100.0));

        OrderRecord orderRecord = new OrderRecord();
        orderRecord.setId(orderId);
        orderRecord.setClient(client);
        orderRecord.setOrderItemList(new ArrayList<>(List.of(existingItem)));

        UpsertOrderItemRequest updatedItemRequest = new UpsertOrderItemRequest(10L, BigDecimal.valueOf(15.0), BigDecimal.valueOf(110.0), 101L);
        UpsertOrderRecordRequest updateRequest = new UpsertOrderRecordRequest(LocalDate.now().plusDays(5), 1L, List.of(updatedItemRequest));

        when(orderRecordRepository.findOrderRecordWithItemsAndClientById(orderId)).thenReturn(Optional.of(orderRecord));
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
        existingItem.setQuantity(BigDecimal.valueOf(5.0));
        existingItem.setPrice(BigDecimal.valueOf(100.0));

        OrderRecord orderRecord = new OrderRecord();
        orderRecord.setId(orderId);
        orderRecord.setClient(client);
        orderRecord.setOrderItemList(new ArrayList<>(List.of(existingItem)));

        UpsertOrderItemRequest updatedItemRequest = new UpsertOrderItemRequest(10L, BigDecimal.valueOf(8.0), BigDecimal.valueOf(110.0), 101L);
        UpsertOrderRecordRequest updateRequest = new UpsertOrderRecordRequest(LocalDate.now().plusDays(5), 1L, List.of(updatedItemRequest));

        when(orderRecordRepository.findOrderRecordWithItemsAndClientById(orderId)).thenReturn(Optional.of(orderRecord));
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
        existingItem.setQuantity(BigDecimal.valueOf(5.0));
        existingItem.setPrice(BigDecimal.valueOf(100.0));

        OrderRecord orderRecord = new OrderRecord();
        orderRecord.setId(orderId);
        orderRecord.setClient(client);
        orderRecord.setOrderItemList(new ArrayList<>(List.of(existingItem)));

        UpsertOrderItemRequest updatedItemRequest = new UpsertOrderItemRequest(10L, BigDecimal.valueOf(15.0), BigDecimal.valueOf(110.0), 101L);
        UpsertOrderRecordRequest updateRequest = new UpsertOrderRecordRequest(LocalDate.now().plusDays(5), 1L, List.of(updatedItemRequest));

        when(orderRecordRepository.findOrderRecordWithItemsAndClientById(orderId)).thenReturn(Optional.of(orderRecord));
        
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

    @Test
    @Transactional
    void testSendOrderRecord_shouldSucceed() {
        Long orderId = 1L;

        Product product1 = new Product();
        product1.setId(101L);
        product1.setInventoryQuantity(BigDecimal.valueOf(50.0));

        Product product2 = new Product();
        product2.setId(102L);
        product2.setInventoryQuantity(BigDecimal.valueOf(30.0));

        OrderItem item1 = new OrderItem();
        item1.setId(1L);
        item1.setProduct(product1);
        item1.setQuantity(BigDecimal.valueOf(10.0));

        OrderItem item2 = new OrderItem();
        item2.setId(2L);
        item2.setProduct(product2);
        item2.setQuantity(BigDecimal.valueOf(5.0));

        OrderRecord orderRecord = new OrderRecord();
        orderRecord.setId(orderId);
        orderRecord.setStatus(OrderStatus.CONFIRMED);
        orderRecord.setOrderItemList(List.of(item1, item2));

        when(orderRecordRepository.findOrderRecordWithItemsAndProductsById(orderId)).thenReturn(Optional.of(orderRecord));
        when(orderRecordRepository.save(any(OrderRecord.class))).thenAnswer(invocation -> invocation.getArgument(0));

        OrderRecord result = orderRecordService.sendOrderRecord(orderId);

        assertNotNull(result);
        assertEquals(OrderStatus.DELIVERED, result.getStatus());
        assertEquals(0, BigDecimal.valueOf(40.0).compareTo(product1.getInventoryQuantity()));
        assertEquals(0, BigDecimal.valueOf(25.0).compareTo(product2.getInventoryQuantity()));

        verify(orderRecordRepository).findOrderRecordWithItemsAndProductsById(orderId);
        verify(productRepository).saveAll(argThat(products -> {
            Set<Product> productSet = (Set<Product>) products;
            return productSet.size() == 2 && productSet.contains(product1) && productSet.contains(product2);
        }));
        verify(orderRecordRepository).save(orderRecord);
    }

    @Test
    @Transactional
    void testSendOrderRecord_shouldThrowException_whenOrderNotFound() {
        Long orderId = 999L;

        when(orderRecordRepository.findOrderRecordWithItemsAndProductsById(orderId)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            orderRecordService.sendOrderRecord(orderId);
        });

        assertEquals(String.format("Order record of id: %d not found.", orderId), exception.getMessage());
        verify(orderRecordRepository).findOrderRecordWithItemsAndProductsById(orderId);
        verifyNoInteractions(productRepository);
        verify(orderRecordRepository, never()).save(any());
    }

    @Test
    @Transactional
    void testSendOrderRecord_shouldThrowException_whenOrderStatusNotConfirmed() {
        Long orderId = 1L;

        OrderRecord orderRecord = new OrderRecord();
        orderRecord.setId(orderId);
        orderRecord.setStatus(OrderStatus.OPEN);

        when(orderRecordRepository.findOrderRecordWithItemsAndProductsById(orderId)).thenReturn(Optional.of(orderRecord));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            orderRecordService.sendOrderRecord(orderId);
        });

        assertEquals("Order record not yet confirmed.", exception.getMessage());
        verify(orderRecordRepository).findOrderRecordWithItemsAndProductsById(orderId);
        verifyNoInteractions(productRepository);
        verify(orderRecordRepository, never()).save(any());
    }

    @Test
    void createOrderRecord_shouldThrowException_whenRequestInvalid() {
        UpsertOrderRecordRequest emptyItems = new UpsertOrderRecordRequest(LocalDate.now(), 1L, Collections.emptyList());
        assertThrows(IllegalArgumentException.class, () -> orderRecordService.createOrderRecord(emptyItems));
    }

    @Test
    void createOrderRecord_shouldThrowException_whenClientNotFound() {
        UpsertOrderItemRequest item = new UpsertOrderItemRequest(null, BigDecimal.ONE, BigDecimal.TEN, 101L);
        UpsertOrderRecordRequest request = new UpsertOrderRecordRequest(LocalDate.now(), 99L, List.of(item));
        when(clientRepository.findById(99L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> orderRecordService.createOrderRecord(request));
        assertEquals("Client not found", ex.getMessage());
    }

    @Test
    void updateOrderRecordStatus_shouldUpdateStatus_whenValid() {
        OrderRecord order = new OrderRecord();
        order.setId(1L);
        order.setStatus(OrderStatus.OPEN);

        when(orderRecordRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRecordRepository.save(any(OrderRecord.class))).thenAnswer(i -> i.getArgument(0));

        OrderRecord result = orderRecordService.updateOrderRecordStatus(OrderStatus.CONFIRMED, 1L);

        assertEquals(OrderStatus.CONFIRMED, result.getStatus());
        verify(orderRecordRepository).save(order);
    }

    @Test
    void updateOrderRecordStatus_shouldThrowException_whenStatusNull() {
        assertThrows(IllegalArgumentException.class, () -> orderRecordService.updateOrderRecordStatus(null, 1L));
    }

    @Test
    void updateOrderRecordStatus_shouldThrowException_whenOrderNotFound() {
        when(orderRecordRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> orderRecordService.updateOrderRecordStatus(OrderStatus.CANCELLED, 99L));
    }

    @Test
    void getAllOrders_shouldReturnMappedDtos() {
        Client client = new Client();
        client.setId(5L);
        client.setCompanyName("Acme");

        OrderRecord order = new OrderRecord();
        order.setId(1L);
        order.setClient(client);
        order.setStatus(OrderStatus.OPEN);
        order.setOrderItemList(List.of());

        when(orderRecordRepository.findAll()).thenReturn(List.of(order));

        List<OrderRecordDTO> result = orderRecordService.getAllOrders();

        assertEquals(1, result.size());
        assertEquals(1L, result.getFirst().getId());
        assertEquals(5L, result.getFirst().getClientId());
        assertEquals("Acme", result.getFirst().getClientName());
    }

    @Test
    void getOrderById_shouldReturnDto_whenExists() {
        OrderRecord order = new OrderRecord();
        order.setId(2L);
        order.setStatus(OrderStatus.CONFIRMED);
        when(orderRecordRepository.findById(2L)).thenReturn(Optional.of(order));

        Optional<OrderRecordDTO> result = orderRecordService.getOrderById(2L);

        assertTrue(result.isPresent());
        assertEquals(2L, result.get().getId());
        assertNull(result.get().getClientId());
    }

    @Test
    void deleteOrder_shouldRestoreInventoryAndDelete_whenHasItems() {
        Product product = new Product();
        product.setId(101L);

        OrderItem item = new OrderItem();
        item.setId(10L);
        item.setProduct(product);
        item.setQuantity(BigDecimal.valueOf(3));
        item.setPrice(BigDecimal.TEN);

        OrderRecord order = new OrderRecord();
        order.setId(1L);
        order.setOrderItemList(List.of(item));

        when(orderRecordRepository.findOrderRecordWithItemsAndClientById(1L)).thenReturn(Optional.of(order));

        orderRecordService.deleteOrder(1L);

        verify(productCacheSingletonService).restore(anyList());
        verify(orderRecordRepository).deleteById(1L);
    }

    @Test
    void deleteOrder_shouldThrowException_whenNotFound() {
        when(orderRecordRepository.findOrderRecordWithItemsAndClientById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> orderRecordService.deleteOrder(99L));
        verify(orderRecordRepository, never()).deleteById(any());
    }

    @Test
    void getConfirmedOrdersByDateAndClient_shouldGroupByDeliveryDateAndClient() {
        LocalDate date = LocalDate.of(2026, 5, 10);
        Client client = new Client();
        client.setId(1L);
        client.setCompanyName("Client A");

        OrderRecord order1 = new OrderRecord();
        order1.setId(1L);
        order1.setClient(client);
        order1.setDeliveryDate(date);
        order1.setStatus(OrderStatus.CONFIRMED);

        OrderRecord order2 = new OrderRecord();
        order2.setId(2L);
        order2.setClient(client);
        order2.setDeliveryDate(date);
        order2.setStatus(OrderStatus.CONFIRMED);

        when(orderRecordRepository.findConfirmedByDeliveryDateBetween(date, date)).thenReturn(List.of(order1, order2));

        Map<LocalDate, List<ClientOrdersDTO>> result = orderRecordService.getConfirmedOrdersByDateAndClient(date, date);

        assertEquals(1, result.size());
        assertTrue(result.containsKey(date));
        assertEquals(1, result.get(date).size());
        assertEquals(2, result.get(date).getFirst().orders().size());
    }
}
