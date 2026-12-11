package pl.inz.zamowieniabackend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.inz.zamowieniabackend.dtos.ProductDailySalesDTO;
import pl.inz.zamowieniabackend.entities.OrderItem;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    @Query("SELECT new pl.inz.zamowieniabackend.dtos.ProductDailySalesDTO(oi.orderRecord.orderDate, SUM(oi.quantity), SUM(oi.quantity * oi.price)) FROM OrderItem oi WHERE oi.product.id = :productId GROUP BY oi.orderRecord.orderDate ORDER BY oi.orderRecord.orderDate")
    List<ProductDailySalesDTO> findDailyQuantityForProduct(@Param("productId") Long productId);

    default Map<LocalDate, ProductDailySalesDTO> findDailyQuantityForProductAsMap(Long productId) {
        return findDailyQuantityForProduct(productId).stream().collect(Collectors.toMap(ProductDailySalesDTO::date, Function.identity()));
    }
}