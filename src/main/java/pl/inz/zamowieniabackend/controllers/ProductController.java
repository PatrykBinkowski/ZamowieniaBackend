package pl.inz.zamowieniabackend.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.inz.zamowieniabackend.entities.Product;
import pl.inz.zamowieniabackend.repositories.OrderItemRepository;
import pl.inz.zamowieniabackend.repositories.ProductRepository;
import pl.inz.zamowieniabackend.summaries.ProductDailySalesSummary;

import java.net.URI;
import java.sql.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static java.net.HttpURLConnection.HTTP_OK;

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

    @DeleteMapping("/bulk-delete")
    public ResponseEntity<String> bulkDelete(@RequestBody List<Long> ids) {
        List<Product> products = productRepository.findProductsWithOrderItems(ids);
        List<Long> productsToDelete = ids.stream()
                .filter(id -> products.stream().noneMatch(product -> product.getId().equals(id)))
            .toList();
        productRepository.deleteAllById(productsToDelete);
        for(Product product : products) {
            if(productsToDelete.contains(product.getId())) {
                products.remove(product);
            } else {
                product.setActive(false);
            }
        }
        productRepository.saveAll(products);
        return ResponseEntity.ok("Deleted " + productsToDelete.size() + " products and " + (products.size()) + " deactivated");
    }

    @GetMapping("/{id}/daily-quantities")
    public ResponseEntity<Map<Date, ProductDailySalesSummary>> getDailyQuantities(@PathVariable Long id) {
        if (!productRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        Map<Date, ProductDailySalesSummary> map;
        map = orderItemRepository.findDailyQuantityForProductAsMap(id);

        return ResponseEntity.ok(map);
    }
}
