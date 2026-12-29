package pl.inz.zamowieniabackend.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.inz.zamowieniabackend.entities.OrderItem;
import pl.inz.zamowieniabackend.entities.OrderRecord;
import pl.inz.zamowieniabackend.enums.OrderStatus;
import pl.inz.zamowieniabackend.repositories.OrderItemRepository;
import pl.inz.zamowieniabackend.requests.UpsertOrderItemRequest;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderItemService {

    private final OrderItemRepository orderItemRepository;
    private final ProductCacheSingletonService productCacheSingletonService;

    public List<OrderItem> getAll() {
        return orderItemRepository.findAll();
    }

    public Optional<OrderItem> getById(Long id) {
        return orderItemRepository.findById(id);
    }

    @Transactional
    public boolean delete(Long id) {
        Optional<OrderItem> existingOpt = orderItemRepository.findById(id);
        if (existingOpt.isEmpty()) {
            return false;
        }

        OrderItem item = existingOpt.get();
        OrderRecord orderRecord = item.getOrderRecord();
        if (orderRecord != null
                && (orderRecord.getStatus() == OrderStatus.OPEN || orderRecord.getStatus() == OrderStatus.CONFIRMED)
                && item.getProduct() != null
                && item.getProduct().getId() != null
                && item.getQuantity() != null) {
            productCacheSingletonService.restore(List.of(new UpsertOrderItemRequest(
                    item.getId(),
                    item.getQuantity(),
                    item.getPrice(),
                    item.getProduct().getId()
            )));
        }

        orderItemRepository.delete(item);
        return true;
    }
}
