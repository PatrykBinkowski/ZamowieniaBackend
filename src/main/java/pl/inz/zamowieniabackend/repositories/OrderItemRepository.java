package pl.inz.zamowieniabackend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.inz.zamowieniabackend.entities.OrderItem;
import pl.inz.zamowieniabackend.summaries.OrderItemSummary;
import pl.inz.zamowieniabackend.summaries.ProductDailySalesSummary;
import pl.inz.zamowieniabackend.summaries.ProductQuantitySummary;

import java.sql.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    @Query("SELECT new pl.inz.zamowieniabackend.summaries.ProductDailySalesSummary(oi.orderRecord.orderDate, SUM(oi.quantity), SUM(oi.quantity * oi.price)) FROM OrderItem oi WHERE oi.product.id = :productId GROUP BY oi.orderRecord.orderDate ORDER BY oi.orderRecord.orderDate")
    List<ProductDailySalesSummary> findDailyQuantityForProduct(@Param("productId") Long productId);

    List<OrderItemSummary> findByOrderRecordId(Long orderRecordId);

    default Map<Date, ProductDailySalesSummary> findDailyQuantityForProductAsMap(Long productId) {
        return findDailyQuantityForProduct(productId).stream().collect(Collectors.toMap(ProductDailySalesSummary::date, Function.identity()));
    }

    List<OrderItemSummary> findAllByIdIn(List<Long> ids);
}