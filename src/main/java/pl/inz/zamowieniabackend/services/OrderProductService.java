package pl.inz.zamowieniabackend.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.inz.zamowieniabackend.entities.OrderProduct;
import pl.inz.zamowieniabackend.entities.OrderRecord;
import pl.inz.zamowieniabackend.entities.Product;
import pl.inz.zamowieniabackend.repositories.OrderProductRepository;
import pl.inz.zamowieniabackend.repositories.OrderRecordRepository;
import pl.inz.zamowieniabackend.repositories.ProductRepository;

@Service
@RequiredArgsConstructor
public class OrderProductService {

    private final OrderProductRepository orderProductRepository;
    private final ProductRepository productRepository;
    private final OrderRecordRepository orderRecordRepository;

    public OrderProduct createFromIds(Integer amount, Double price, Long productId, Long orderRecordId) {
        if (amount == null || price == null || productId == null || orderRecordId == null) {
            throw new IllegalArgumentException("Missing required fields for OrderProduct creation");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));
        OrderRecord orderRecord = orderRecordRepository.findById(orderRecordId)
                .orElseThrow(() -> new IllegalArgumentException("OrderRecord not found: " + orderRecordId));

        OrderProduct op = new OrderProduct();
        op.setAmount(amount);
        op.setPrice(price);
        op.setProduct(product);
        op.setOrderRecord(orderRecord);
        return orderProductRepository.save(op);
    }

    public OrderProduct createForOrder(Integer amount, Double price, Long productId, OrderRecord orderRecord) {
        if (amount == null || price == null || productId == null || orderRecord == null || orderRecord.getId() == null) {
            throw new IllegalArgumentException("Missing required fields for OrderProduct creation within OrderRecord");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));

        OrderProduct op = new OrderProduct();
        op.setAmount(amount);
        op.setPrice(price);
        op.setProduct(product);
        op.setOrderRecord(orderRecord);
        return orderProductRepository.save(op);
    }
}
