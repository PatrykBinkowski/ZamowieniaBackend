package pl.inz.zamowieniabackend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.inz.zamowieniabackend.entities.OrderItem;

import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    @Query("SELECT oi.orderRecord.orderDate, SUM(oi.quantity), SUM(oi.quantity * oi.price) FROM OrderItem oi WHERE oi.product.id = :productId GROUP BY oi.orderRecord.orderDate ORDER BY oi.orderRecord.orderDate")
    List<Object[]> findDailyQuantityForProduct(@Param("productId") Long productId);
}