package pl.inz.zamowieniabackend.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.inz.zamowieniabackend.entities.OrderItem;
import pl.inz.zamowieniabackend.entities.OrderRecord;
import pl.inz.zamowieniabackend.entities.Product;
import pl.inz.zamowieniabackend.repositories.OrderItemRepository;
import pl.inz.zamowieniabackend.repositories.OrderRecordRepository;
import pl.inz.zamowieniabackend.repositories.ProductRepository;
import pl.inz.zamowieniabackend.requests.CreateOrderItemRequest;
import pl.inz.zamowieniabackend.services.OrderItemService;

import java.net.URI;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/order-products")
@RequiredArgsConstructor
public class OrderItemController {

    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;
    private final OrderRecordRepository orderRecordRepository;
    private final OrderItemService orderItemService;

    @GetMapping
    public List<OrderItem> getAll() {
        return orderItemRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderItem> getById(@PathVariable Long id) {
        return orderItemRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<OrderItem> create(@RequestBody OrderItem orderItem) {
        // Attach product if only id provided
        if (orderItem.getProduct() != null && orderItem.getProduct().getId() != null) {
            Optional<Product> p = productRepository.findById(orderItem.getProduct().getId());
            if (p.isEmpty()) return ResponseEntity.badRequest().build();
            orderItem.setProduct(p.get());
        }
        // Attach orderRecord if only id provided
        if (orderItem.getOrderRecord() != null && orderItem.getOrderRecord().getId() != null) {
            Optional<OrderRecord> or = orderRecordRepository.findById(orderItem.getOrderRecord().getId());
            if (or.isEmpty()) return ResponseEntity.badRequest().build();
            orderItem.setOrderRecord(or.get());
        }
        OrderItem saved = orderItemRepository.save(orderItem);
        return ResponseEntity.created(URI.create("/api/order-products/" + saved.getId())).body(saved);
    }

    // New endpoint supporting flat JSON with ids: {"amount":2, "price":3999.99, "product":1, "orderRecord":1}
    @PostMapping("/create")
    public ResponseEntity<OrderItem> createFromIds(@RequestBody CreateOrderItemRequest req) {
        try {
            OrderItem saved = orderItemService.createFromIds(
                    req.getQuantity(),
                    req.getPrice(),
                    req.getProductId(),
                    req.getOrderRecordId()
            );
            return ResponseEntity.created(URI.create("/api/order-products/" + saved.getId())).body(saved);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<OrderItem> update(@PathVariable Long id, @RequestBody OrderItem orderItem) {
        return orderItemRepository.findById(id)
                .map(existing -> {
                    orderItem.setId(existing.getId());
                    if (orderItem.getProduct() != null && orderItem.getProduct().getId() != null) {
                        productRepository.findById(orderItem.getProduct().getId())
                                .ifPresent(orderItem::setProduct);
                    }
                    if (orderItem.getOrderRecord() != null && orderItem.getOrderRecord().getId() != null) {
                        orderRecordRepository.findById(orderItem.getOrderRecord().getId())
                                .ifPresent(orderItem::setOrderRecord);
                    }
                    OrderItem saved = orderItemRepository.save(orderItem);
                    return ResponseEntity.ok(saved);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!orderItemRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        orderItemRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
