package pl.inz.zamowieniabackend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.inz.zamowieniabackend.entities.OrderRecord;
import pl.inz.zamowieniabackend.summaries.OrderRecordSummary;
import pl.inz.zamowieniabackend.summaries.ProductQuantitySummary;

import java.sql.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Repository
public interface OrderRecordRepository extends JpaRepository<OrderRecord, Long> {
    @Query("SELECT oi.product.id, SUM(oi.quantity) FROM OrderRecord or JOIN OrderItem oi ON or.id = oi.orderRecord.id WHERE or.status = 0 OR or.status = 1 GROUP BY oi.product.id")
    List<ProductQuantitySummary> findRecordItemsFromOpenAndConfirmedOrders();

    @Query("SELECT DISTINCT o FROM OrderRecord o LEFT JOIN FETCH o.orderItemList LEFT JOIN FETCH o.client WHERE o.id = :id")
    Optional<OrderRecord> findOrderRecordWithItemsById(@Param("id") Long id);

    default Map<Long, ProductQuantitySummary> findRecordItemsFromOpenAndConfirmedOrdersAsMap() {
        return findRecordItemsFromOpenAndConfirmedOrders().stream().collect(Collectors.toMap(ProductQuantitySummary::productId, Function.identity()));
    }

    @Query("SELECT new pl.inz.zamowieniabackend.summaries.OrderRecordSummary(or.id, or.client.id, or.orderDate, or.deliveryDate, or.status) FROM OrderRecord or WHERE or.id = :id")
    Optional<OrderRecordSummary> findSummaryById(@Param("id") long id);

    @Query("SELECT or FROM OrderRecord or LEFT JOIN FETCH or.orderItemList LEFT JOIN FETCH or.client WHERE or.deliveryDate BETWEEN :deliveryDateAfter AND :deliveryDateBefore AND or.status = 1")
    List<OrderRecord> findConfirmedByDeliveryDateBetween(Date deliveryDateAfter, Date deliveryDateBefore);
}