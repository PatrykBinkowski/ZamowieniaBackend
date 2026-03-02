package pl.inz.zamowieniabackend.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.inz.zamowieniabackend.entities.Product;
import pl.inz.zamowieniabackend.repositories.OrderItemRepository;
import pl.inz.zamowieniabackend.repositories.ProductRepository;

import java.net.URI;
import java.sql.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductRepository productRepository;
    private final OrderItemRepository orderItemRepository;

    @GetMapping
    public ResponseEntity<Map<String, List<Product>>> getAllByCategory() {
        Optional<Map<String, List<Product>>> result = Optional.of(productRepository.findAllGroupedByCategory());
        return result.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/all")
    public ResponseEntity<List<Product>> getAll() {
        Optional<List<Product>> result = Optional.of(productRepository.findAll());
        return result.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getById(@PathVariable Long id) {
        return productRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Product> create(@RequestBody Product product) {
        Product saved = productRepository.save(product);
        return ResponseEntity.created(URI.create("/api/products/" + saved.getId())).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Product> update(@PathVariable Long id, @RequestBody Product product) {
        return productRepository.findById(id)
                .map(existing -> {
                    product.setId(existing.getId());
                    Product saved = productRepository.save(product);
                    return ResponseEntity.ok(saved);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!productRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        productRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/daily-quantities")
    public ResponseEntity<Map<Date, pl.inz.zamowieniabackend.requests.GetDailyQuantitiesRequest>> getDailyQuantities(@PathVariable Long id) {
        if (!productRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        List<Object[]> results = orderItemRepository.findDailyQuantityForProduct(id);
        Map<Date, pl.inz.zamowieniabackend.requests.GetDailyQuantitiesRequest> map = new LinkedHashMap<>();
        for (Object[] row : results) {
            Date date = (Date) row[0];
            Number qty = (Number) row[1];
            Number price = (Number) row[2];
            if (date != null) {
                double quantityVal = qty != null ? qty.doubleValue() : 0.0;
                double priceVal = price != null ? price.doubleValue() : 0.0;
                map.put(date, new pl.inz.zamowieniabackend.requests.GetDailyQuantitiesRequest(priceVal, quantityVal));
            }
        }
        return ResponseEntity.ok(map);
    }
}
