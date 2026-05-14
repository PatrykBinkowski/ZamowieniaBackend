package pl.inz.zamowieniabackend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pl.inz.zamowieniabackend.entities.Product;
import pl.inz.zamowieniabackend.summaries.ProductSalesSummary;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    @Query("SELECT p FROM Product p ORDER BY p.category, p.name")
    List<Product> findAllProducts();

    default Map<String, List<Product>> findAllGroupedByCategory() {
        return findAllProducts().stream()
                .collect(Collectors.groupingBy(Product::getCategory));
    }

    @Query("SELECT new pl.inz.zamowieniabackend.summaries.ProductSalesSummary(p.id, p.name, SUM(oi.quantity), SUM(oi.price * oi.quantity), SUM(p.purchasePrice * oi.quantity)) FROM Product p JOIN FETCH OrderItem oi ON p.id = oi.product.id GROUP BY p.id")
    List<ProductSalesSummary> findProductSalesSummary();

    @Query("SELECT DISTINCT p FROM Product p JOIN OrderItem oi ON p.id = oi.product.id")
    List<Product> findProductsWithOrderItems(List<Long> ids);
}