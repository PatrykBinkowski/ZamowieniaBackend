package pl.inz.zamowieniabackend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.inz.zamowieniabackend.entities.Product;
import pl.inz.zamowieniabackend.summaries.ProductProfitSummary;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    @Query("SELECT p FROM Product p WHERE p.isActive = true")
    List<Product> findAll();

    @Query("SELECT p FROM Product p WHERE p.id = :id AND p.isActive = true")
    Optional<Product> findById(@Param("id") Long id);

    @Query("SELECT CASE WHEN COUNT(p) > 0 THEN TRUE ELSE FALSE END FROM Product p WHERE p.id = :id AND p.isActive = true")
    boolean existsById(@Param("id") Long id);

    @Query("SELECT p FROM Product p WHERE p.isActive = true ORDER BY p.category, p.name")
    List<Product> findAllProducts();

    default Map<String, List<Product>> findAllGroupedByCategory() {
        return findAllProducts().stream()
                .collect(Collectors.groupingBy(p -> p.getCategory() != null ? p.getCategory() : "Inne"));
    }

    @Query("SELECT COUNT(p) FROM Product p WHERE p.id IN :ids AND p.isActive = true")
    long countByIdIn(List<Long> ids);

    @Query("SELECT DISTINCT p FROM Product p JOIN OrderItem oi ON p.id = oi.product.id WHERE p.id IN :ids")
    List<Product> findProductsWithOrderItems(List<Long> ids);

    @Query("SELECT new pl.inz.zamowieniabackend.summaries.ProductProfitSummary(p.id, p.name, SUM(oi.quantity), SUM(oi.price * oi.quantity), SUM(p.purchasePrice * oi.quantity)) " +
            "FROM OrderRecord or JOIN OrderItem oi ON or.id = oi.orderRecord.id " +
            "JOIN Product p ON oi.product.id = p.id " +
            "WHERE or.deliveryDate BETWEEN :deliveryDateAfter AND :deliveryDateBefore " +
            "GROUP BY p.id, p.name")
    List<ProductProfitSummary> findProductProfitFromDeliveryDateBetween(LocalDate deliveryDateAfter, LocalDate deliveryDateBefore);
}