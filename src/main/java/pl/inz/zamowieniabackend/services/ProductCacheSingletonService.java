package pl.inz.zamowieniabackend.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import pl.inz.zamowieniabackend.entities.Product;
import pl.inz.zamowieniabackend.repositories.OrderRecordRepository;
import pl.inz.zamowieniabackend.repositories.ProductRepository;
import pl.inz.zamowieniabackend.requests.UpsertOrderItemRequest;
import pl.inz.zamowieniabackend.summaries.ProductQuantitySummary;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

@Service
@Scope(ConfigurableBeanFactory.SCOPE_SINGLETON)
@Component
public class ProductCacheSingletonService {
    private final ProductRepository productRepository;
    private final OrderRecordRepository orderRecordRepository;

    private final ConcurrentHashMap<Long, Double> cache = new ConcurrentHashMap<>();

    private final ReadWriteLock lock = new ReentrantReadWriteLock();

    @Autowired
    ProductCacheSingletonService(ProductRepository productRepository, OrderRecordRepository orderRecordRepository) {
        this.productRepository = productRepository;
        this.orderRecordRepository = orderRecordRepository;
        buildCache();
    }

    private void buildCache() {
        List<Product> products = productRepository.findAll();
        Map<Long, ProductQuantitySummary> recordItemRetrievals = orderRecordRepository.findRecordItemsFromOpenAndConfirmedOrdersAsMap();
        for (Product product : products) {
            product.setInventoryQuantity(product.getInventoryQuantity() - recordItemRetrievals.get(product.getId()).quantitySum());
            cache.put(product.getId(), product.getInventoryQuantity());
        }
    }

    public boolean checkAndDeduct(List<UpsertOrderItemRequest> items) {
        lock.writeLock().lock();
        try {
            for (UpsertOrderItemRequest item : items) {
                Double available = cache.get(item.getProductId());
                if (available == null) {
                    throw new IllegalArgumentException("No such product: " + item.getProductId());
                }
                if(available < item.getQuantity()) {
                    return false;
                }
            }

            for (UpsertOrderItemRequest item : items) {
                cache.compute(item.getProductId(), (id, current) -> current - item.getQuantity());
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
            cache.clear();
            buildCache();
        } finally {
            lock.writeLock().unlock();
        }
    }

    public Map<Long, Double> getCache() {
        return cache;
    }
}
