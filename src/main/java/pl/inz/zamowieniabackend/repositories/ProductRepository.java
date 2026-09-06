package pl.inz.zamowieniabackend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pl.inz.zamowieniabackend.entities.Product;
import pl.inz.zamowieniabackend.summaries.ProductSalesSummary;
import pl.inz.zamowieniabackend.summaries.ProductProfitSummary;

import java.sql.Date;
import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.stream.Collectors;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    @Query("SELECT p FROM Product p WHERE p.isActive = true ORDER BY p.category, p.name")
    List<Product> findAllProducts();

    default Map<String, List<Product>> findAllGroupedByCategory() {
        return findAllProducts().stream()
                .collect(Collectors.groupingBy(Product::getCategory));
    }

    @Query("SELECT new pl.inz.zamowieniabackend.summaries.ProductSalesSummary(p.id, p.name, SUM(oi.quantity), SUM(oi.price * oi.quantity), SUM(p.purchasePrice * oi.quantity)) FROM Product p JOIN OrderItem oi ON p.id = oi.product.id GROUP BY p.id, p.name")
    List<ProductSalesSummary> findProductSalesSummary();

    @Query("SELECT COUNT(p) FROM Product p WHERE p.id IN :ids")
    long countByIdIn(List<Long> ids);

    @Query("SELECT DISTINCT p FROM Product p JOIN OrderItem oi ON p.id = oi.product.id WHERE p.id IN :ids")
    List<Product> findProductsWithOrderItems(List<Long> ids);

    @Query("SELECT new pl.inz.zamowieniabackend.summaries.ProductProfitSummary(p.id, p.name, SUM(oi.quantity), SUM(oi.price * oi.quantity), SUM(p.purchasePrice * oi.quantity), (SUM(oi.price * oi.quantity) - SUM(p.purchasePrice * oi.quantity))) " +
            "FROM OrderRecord or JOIN OrderItem oi ON or.id = oi.orderRecord.id " +
            "JOIN Product p ON oi.product.id = p.id " +
            "WHERE or.deliveryDate BETWEEN :deliveryDateAfter AND :deliveryDateBefore " +
            "GROUP BY p.id, p.name")
    List<ProductProfitSummary> findProductProfitFromDeliveryDateBetween(Date deliveryDateAfter, Date deliveryDateBefore);

    @Query("SELECT new pl.inz.zamowieniabackend.summaries.ProductProfitSummary(p.id, p.name, SUM(oi.quantity), SUM(oi.price * oi.quantity), SUM(p.purchasePrice * oi.quantity), (SUM(oi.price * oi.quantity) - SUM(p.purchasePrice * oi.quantity))) " +
            "FROM OrderItem oi " +
            "JOIN Product p ON oi.product.id = p.id " +
            "WHERE p.id = :productId " +
            "GROUP BY p.id, p.name")
    ProductProfitSummary findProductProfitById(Long productId);

    @Query("SELECT new pl.inz.zamowieniabackend.summaries.ProductProfitSummary(p.id, p.name, SUM(oi.quantity), SUM(oi.price * oi.quantity), SUM(p.purchasePrice * oi.quantity), (SUM(oi.price * oi.quantity) - SUM(p.purchasePrice * oi.quantity))) " +
            "FROM OrderRecord or JOIN OrderItem oi ON or.id = oi.orderRecord.id " +
            "JOIN Product p ON oi.product.id = p.id " +
            "WHERE or.status = :status " +
            "GROUP BY p.id, p.name")
    List<ProductProfitSummary> findProductProfitByStatus(int status);

    @Query("SELECT new pl.inz.zamowieniabackend.summaries.ProductProfitSummary(p.id, p.name, SUM(oi.quantity), SUM(oi.price * oi.quantity), SUM(p.purchasePrice * oi.quantity), (SUM(oi.price * oi.quantity) - SUM(p.purchasePrice * oi.quantity))) " +
            "FROM OrderRecord or JOIN OrderItem oi ON or.id = oi.orderRecord.id " +
            "JOIN Product p ON oi.product.id = p.id " +
            "WHERE or.status = :status AND p.id IN :productIds " +
            "GROUP BY p.id, p.name")
    List<ProductProfitSummary> findProductProfitFromProductIds(int status, List<Long> productIds);
}