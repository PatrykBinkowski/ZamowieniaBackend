package pl.inz.zamowieniabackend.services;

import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pl.inz.zamowieniabackend.entities.Product;
import pl.inz.zamowieniabackend.repositories.OrderItemRepository;
import pl.inz.zamowieniabackend.repositories.ProductRepository;
import pl.inz.zamowieniabackend.summaries.ProductDailySalesSummary;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@AllArgsConstructor(onConstructor_ = @Autowired)
public class ProductService {
    private final ProductRepository productRepository;
    private final OrderItemRepository orderItemRepository;

    public Map<String, List<Product>> getAllByCategory() {
        return productRepository.findAllGroupedByCategory();
    }

    public List<Product> getAll() {
        return productRepository.findAll();
    }

    public Optional<Product> getById(Long id) {
        return productRepository.findById(id);
    }

    public Product create(Product product) {
        return productRepository.save(product);
    }

    public Optional<Product> update(Long id, Product product) {
        return productRepository.findById(id)
                .map(existing -> {
                    product.setId(existing.getId());
                    return productRepository.save(product);
                });
    }

    public Optional<String> delete(Long id) {
        if (!productRepository.existsById(id)) {
            return Optional.empty();
        }
        List<Product> products = productRepository.findProductsWithOrderItems(List.of(id));
        if (!products.isEmpty()) {
            products.getFirst().setActive(false);
            productRepository.save(products.getFirst());
            return Optional.of("Product " + id + " deactivated");
        } else {
            productRepository.deleteById(id);
            return Optional.of("Product " + id + " deleted");
        }
    }

    public String bulkDelete(List<Long> ids) {
        List<Product> products = new ArrayList<>(productRepository.findProductsWithOrderItems(ids));
        List<Long> productIdsToDelete = ids.stream()
                .filter(id -> products.stream().noneMatch(product -> product.getId().equals(id)))
                .toList();
        List<Product> productsToDelete = new ArrayList<>();
        productRepository.deleteAllById(productIdsToDelete);
        for (Product product : products) {
            if (productIdsToDelete.contains(product.getId())) {
                productsToDelete.add(product);
            } else {
                product.setActive(false);
            }
        }
        products.removeAll(productsToDelete);
        productRepository.saveAll(products);
        return "Deleted " + productIdsToDelete.size() + " products and " + (products.size()) + " deactivated";
    }

    public Optional<Map<LocalDate, ProductDailySalesSummary>> getDailyQuantities(Long id) {
        if (!productRepository.existsById(id)) {
            return Optional.empty();
        }
        return Optional.of(orderItemRepository.findDailyQuantityForProductAsMap(id));
    }
}
