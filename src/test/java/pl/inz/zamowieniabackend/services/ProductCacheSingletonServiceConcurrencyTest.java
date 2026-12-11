package pl.inz.zamowieniabackend.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.inz.zamowieniabackend.requests.UpsertOrderItemRequest;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class ProductCacheSingletonServiceConcurrencyTest {
    @InjectMocks
    private ProductCacheSingletonService service;

    @BeforeEach
    void setUp() {
        service.getCache().clear();
        service.getCache().put(1L, BigDecimal.valueOf(10.0));
    }

    @Test
    void testConcurrentCheckAndDeduct_bothSucceed() throws InterruptedException {
        int numberOfThreads = 2;
        ExecutorService executorService = Executors.newFixedThreadPool(numberOfThreads);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch finishLatch = new CountDownLatch(numberOfThreads);
        
        UpsertOrderItemRequest item = new UpsertOrderItemRequest(null, BigDecimal.valueOf(4.0), BigDecimal.valueOf(10.0), 1L);
        List<UpsertOrderItemRequest> items = List.of(item);

        AtomicInteger successCount = new AtomicInteger(0);

        for (int i = 0; i < numberOfThreads; i++) {
            executorService.submit(() -> {
                try {
                    startLatch.await();
                    if (service.checkAndDeduct(items)) {
                        successCount.incrementAndGet();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    finishLatch.countDown();
                }
            });
        }

        startLatch.countDown();
        finishLatch.await(5, TimeUnit.SECONDS);
        executorService.shutdown();

        assertEquals(2, successCount.get(), "Both requests should succeed");
        assertEquals(0, BigDecimal.valueOf(2.0).compareTo(service.getCache().get(1L)), "Inventory should be 2.0 (10 - 4 - 4)");
    }

    @Test
    void testConcurrentCheckAndDeduct_oneSucceedsOneFails() throws InterruptedException {
        int numberOfThreads = 2;
        ExecutorService executorService = Executors.newFixedThreadPool(numberOfThreads);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch finishLatch = new CountDownLatch(numberOfThreads);
        
        // Each request asks for 6.0, total 12.0, but only 10.0 available
        UpsertOrderItemRequest item = new UpsertOrderItemRequest(null, BigDecimal.valueOf(6.0), BigDecimal.valueOf(10.0), 1L);
        List<UpsertOrderItemRequest> items = List.of(item);

        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);

        for (int i = 0; i < numberOfThreads; i++) {
            executorService.submit(() -> {
                try {
                    startLatch.await();
                    if (service.checkAndDeduct(items)) {
                        successCount.incrementAndGet();
                    } else {
                        failCount.incrementAndGet();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    finishLatch.countDown();
                }
            });
        }

        startLatch.countDown();
        finishLatch.await(5, TimeUnit.SECONDS);
        executorService.shutdown();

        assertEquals(1, successCount.get(), "Exactly one request should succeed");
        assertEquals(1, failCount.get(), "Exactly one request should fail");
        assertEquals(0, BigDecimal.valueOf(4.0).compareTo(service.getCache().get(1L)), "Inventory should be 4.0 (10 - 6)");
    }
}
