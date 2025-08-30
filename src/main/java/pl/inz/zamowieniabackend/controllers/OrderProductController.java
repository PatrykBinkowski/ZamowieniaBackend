package pl.inz.zamowieniabackend.controllers;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.inz.zamowieniabackend.entities.OrderProduct;
import pl.inz.zamowieniabackend.entities.OrderRecord;
import pl.inz.zamowieniabackend.entities.Product;
import pl.inz.zamowieniabackend.repositories.OrderProductRepository;
import pl.inz.zamowieniabackend.repositories.OrderRecordRepository;
import pl.inz.zamowieniabackend.repositories.ProductRepository;
import pl.inz.zamowieniabackend.services.OrderProductService;

import java.net.URI;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/order-products")
@RequiredArgsConstructor
public class OrderProductController {

    private final OrderProductRepository orderProductRepository;
    private final ProductRepository productRepository;
    private final OrderRecordRepository orderRecordRepository;
    private final OrderProductService orderProductService;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    static class CreateOrderProductRequest {
        private Integer amount;
        private Double price;
        private Long product;      // product id
        private Long orderRecord;  // orderRecord id
    }

    @GetMapping
    public List<OrderProduct> getAll() {
        return orderProductRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderProduct> getById(@PathVariable Long id) {
        return orderProductRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<OrderProduct> create(@RequestBody OrderProduct orderProduct) {
        // Attach product if only id provided
        if (orderProduct.getProduct() != null && orderProduct.getProduct().getId() != null) {
            Optional<Product> p = productRepository.findById(orderProduct.getProduct().getId());
            if (p.isEmpty()) return ResponseEntity.badRequest().build();
            orderProduct.setProduct(p.get());
        }
        // Attach orderRecord if only id provided
        if (orderProduct.getOrderRecord() != null && orderProduct.getOrderRecord().getId() != null) {
            Optional<OrderRecord> or = orderRecordRepository.findById(orderProduct.getOrderRecord().getId());
            if (or.isEmpty()) return ResponseEntity.badRequest().build();
            orderProduct.setOrderRecord(or.get());
        }
        OrderProduct saved = orderProductRepository.save(orderProduct);
        return ResponseEntity.created(URI.create("/api/order-products/" + saved.getId())).body(saved);
    }

    // New endpoint supporting flat JSON with ids: {"amount":2, "price":3999.99, "product":1, "orderRecord":1}
    @PostMapping("/create")
    public ResponseEntity<OrderProduct> createFromIds(@RequestBody CreateOrderProductRequest req) {
        try {
            OrderProduct saved = orderProductService.createFromIds(
                    req.getAmount(),
                    req.getPrice(),
                    req.getProduct(),
                    req.getOrderRecord()
            );
            return ResponseEntity.created(URI.create("/api/order-products/" + saved.getId())).body(saved);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<OrderProduct> update(@PathVariable Long id, @RequestBody OrderProduct orderProduct) {
        return orderProductRepository.findById(id)
                .map(existing -> {
                    orderProduct.setId(existing.getId());
                    if (orderProduct.getProduct() != null && orderProduct.getProduct().getId() != null) {
                        productRepository.findById(orderProduct.getProduct().getId())
                                .ifPresent(orderProduct::setProduct);
                    }
                    if (orderProduct.getOrderRecord() != null && orderProduct.getOrderRecord().getId() != null) {
                        orderRecordRepository.findById(orderProduct.getOrderRecord().getId())
                                .ifPresent(orderProduct::setOrderRecord);
                    }
                    OrderProduct saved = orderProductRepository.save(orderProduct);
                    return ResponseEntity.ok(saved);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!orderProductRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        orderProductRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
