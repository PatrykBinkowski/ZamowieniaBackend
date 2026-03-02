package pl.inz.zamowieniabackend.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.inz.zamowieniabackend.entities.OrderItem;
import pl.inz.zamowieniabackend.entities.OrderRecord;
import pl.inz.zamowieniabackend.entities.Product;
import pl.inz.zamowieniabackend.repositories.OrderItemRepository;
import pl.inz.zamowieniabackend.repositories.OrderRecordRepository;
import pl.inz.zamowieniabackend.repositories.ProductRepository;

@Service
@RequiredArgsConstructor
public class OrderItemService {

    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;
    private final OrderRecordRepository orderRecordRepository;

    public OrderItem createFromIds(Integer amount, Double price, Long productId, Long orderRecordId) {
        if (amount == null || price == null || productId == null || orderRecordId == null) {
            throw new IllegalArgumentException("Missing required fields for OrderProduct creation");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));
        OrderRecord orderRecord = orderRecordRepository.findById(orderRecordId)
                .orElseThrow(() -> new IllegalArgumentException("OrderRecord not found: " + orderRecordId));

        OrderItem op = new OrderItem();
        op.setQuantity(amount);
        op.setPrice(price);
        op.setProduct(product);
        op.setOrderRecord(orderRecord);
        return orderItemRepository.save(op);
    }
}
