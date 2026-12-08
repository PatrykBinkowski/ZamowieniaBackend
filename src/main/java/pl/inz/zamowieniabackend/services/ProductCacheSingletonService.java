package pl.inz.zamowieniabackend.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import pl.inz.zamowieniabackend.entities.Product;
import pl.inz.zamowieniabackend.repositories.OrderRecordRepository;
import pl.inz.zamowieniabackend.repositories.ProductRepository;
import pl.inz.zamowieniabackend.requests.UpsertOrderItemRequest;
import pl.inz.zamowieniabackend.summaries.ProductQuantitySummary;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

@Service
@Scope(ConfigurableBeanFactory.SCOPE_SINGLETON)
public class ProductCacheSingletonService {
    private final ProductRepository productRepository;
    private final OrderRecordRepository orderRecordRepository;

    private final ConcurrentHashMap<Long, BigDecimal> cache = new ConcurrentHashMap<>();

    private final ReadWriteLock lock = new ReentrantReadWriteLock();

    private AtomicBoolean refreshNeeded = new AtomicBoolean(false);

    @Autowired
    ProductCacheSingletonService(ProductRepository productRepository, OrderRecordRepository orderRecordRepository) {
        this.productRepository = productRepository;
        this.orderRecordRepository = orderRecordRepository;
    }

    private void buildCache() {
        List<Product> products = productRepository.findAll();
        Map<Long, ProductQuantitySummary> recordItemRetrievals = orderRecordRepository.findRecordItemsFromOpenAndConfirmedOrdersAsMap();
        System.out.println(recordItemRetrievals);
        for (Product product : products) {
            if(recordItemRetrievals.containsKey(product.getId())) {
                product.setInventoryQuantity(product.getInventoryQuantity().subtract(recordItemRetrievals.get(product.getId()).quantitySum()));
            } else {
                product.setInventoryQuantity(product.getInventoryQuantity());
            }
            cache.put(product.getId(), product.getInventoryQuantity());
        }
        System.out.println(cache);
    }

    public boolean check(List<UpsertOrderItemRequest> items) {
        lock.writeLock().lock();
        try {
            if(refreshNeeded.getAndSet(false)) {
                forceRefresh();
            }
            for (UpsertOrderItemRequest item : items) {
                BigDecimal available = cache.get(item.getProductId());
                if (available == null) {
                    throw new IllegalArgumentException("No such product: " + item.getProductId());
                }
                if(available.compareTo(item.getQuantity()) < 0) {
                    return false;
                }
            }
            return true;
        } finally {
            lock.writeLock().unlock();
        }
    }

    public void deduct(List<UpsertOrderItemRequest> items) {
        lock.writeLock().lock();
        try {
            for (UpsertOrderItemRequest item : items) {
                BigDecimal available = cache.get(item.getProductId());
                if(available == null || available.compareTo(item.getQuantity()) < 0) {
                    throw new IllegalArgumentException("Not enough inventory for product: " + item.getProductId());
                }
                cache.compute(item.getProductId(), (id, current) -> current.subtract(item.getQuantity()));
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    public boolean checkAndDeduct(List<UpsertOrderItemRequest> items) {
        lock.writeLock().lock();
        try {
            if(refreshNeeded.getAndSet(false)) {
                forceRefresh();
            }
            for (UpsertOrderItemRequest item : items) {
                BigDecimal available = cache.get(item.getProductId());
                if (available == null) {
                    throw new IllegalArgumentException("No such product: " + item.getProductId());
                }
                if(available.compareTo(item.getQuantity()) < 0) {
                    return false;
                }
            }

            for (UpsertOrderItemRequest item : items) {
                cache.compute(item.getProductId(), (id, current) -> current.subtract(item.getQuantity()));
            }
            return true;
        } finally {
            lock.writeLock().unlock();
        }
    }

    public void forceRefresh() {
        lock.writeLock().lock();
        try {
            cache.clear();
            buildCache();
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Scheduled(fixedRate = 300000)
    public void scheduledRefresh() {
        lock.writeLock().lock();
        try {
            System.out.println("Scheduled refresh");
            cache.clear();
            buildCache();
        } finally {
            lock.writeLock().unlock();
        }
    }

    public void restore(List<UpsertOrderItemRequest> items) {
        lock.writeLock().lock();
        try {
            for (UpsertOrderItemRequest item : items) {
                cache.compute(item.getProductId(), (id, current) -> {
                    if (current == null) return item.getQuantity();
                    return current.add(item.getQuantity());
                });
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    public Map<Long, BigDecimal> getCache() {
        return cache;
    }
}
