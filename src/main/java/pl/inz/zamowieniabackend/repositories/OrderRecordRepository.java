package pl.inz.zamowieniabackend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.inz.zamowieniabackend.dtos.ProductProfitDTO;
import pl.inz.zamowieniabackend.dtos.ProductQuantityDTO;
import pl.inz.zamowieniabackend.entities.OrderRecord;
import pl.inz.zamowieniabackend.enums.OrderStatus;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Repository
public interface OrderRecordRepository extends JpaRepository<OrderRecord, Long> {
    @Query("SELECT new pl.inz.zamowieniabackend.dtos.ProductQuantityDTO(oi.product.id, SUM(oi.quantity)) FROM OrderRecord or JOIN OrderItem oi ON or.id = oi.orderRecord.id WHERE or.status = OrderStatus.OPEN OR or.status = OrderStatus.CONFIRMED GROUP BY oi.product.id")
    List<ProductQuantityDTO> findRecordItemsFromOpenAndConfirmedOrders();

    @Query("SELECT DISTINCT o FROM OrderRecord o LEFT JOIN FETCH o.orderItemList LEFT JOIN FETCH o.client WHERE o.id = :id")
    Optional<OrderRecord> findOrderRecordWithItemsAndClientById(@Param("id") Long id);

    @Query("SELECT DISTINCT o FROM OrderRecord o " +
            "LEFT JOIN FETCH o.orderItemList oi " +
            "LEFT JOIN FETCH oi.product " +
            "WHERE o.id = :id")
    Optional<OrderRecord> findOrderRecordWithItemsAndProductsById(@Param("id") Long id);

    default Map<Long, ProductQuantityDTO> findRecordItemsFromOpenAndConfirmedOrdersAsMap() {
        List<ProductQuantityDTO> quantities = findRecordItemsFromOpenAndConfirmedOrders();
        return quantities.stream().collect(Collectors.toMap(ProductQuantityDTO::productId, Function.identity()));
    }

    @Query("SELECT DISTINCT o FROM OrderRecord o " +
            "LEFT JOIN FETCH o.client " +
            "LEFT JOIN FETCH o.orderItemList " +
            "WHERE o.status = OrderStatus.CONFIRMED " +
            "AND o.deliveryDate BETWEEN :dateFrom AND :dateTo")
    List<OrderRecord> findConfirmedByDeliveryDateBetween(@Param("dateFrom") LocalDate dateFrom,
                                                         @Param("dateTo") LocalDate dateTo);

    @Query("SELECT DISTINCT o FROM OrderRecord o " +
            "LEFT JOIN FETCH o.client " +
            "LEFT JOIN FETCH o.orderItemList oi " +
            "LEFT JOIN FETCH oi.product " +
            "WHERE o.status IN :statuses " +
            "AND o.deliveryDate BETWEEN :dateFrom AND :dateTo")
    List<OrderRecord> findByStatusInAndDeliveryDateBetween(@Param("statuses") Collection<OrderStatus> statuses,
                                                           @Param("dateFrom") LocalDate dateFrom,
                                                           @Param("dateTo") LocalDate dateTo);

    @Query("SELECT DISTINCT o FROM OrderRecord o " +
            "LEFT JOIN FETCH o.client " +
            "LEFT JOIN FETCH o.orderItemList " +
            "WHERE o.status = OrderStatus.OPEN " +
            "AND o.deliveryDate BETWEEN :dateFrom AND :dateTo")
    List<OrderRecord> findOpenByDeliveryDateBetween(@Param("dateFrom") LocalDate dateFrom,
                                                    @Param("dateTo") LocalDate dateTo);

    @Query("SELECT new pl.inz.zamowieniabackend.dtos.ProductProfitDTO(p.id, p.name, SUM(oi.quantity), SUM(oi.price * oi.quantity), SUM(p.purchasePrice * oi.quantity)) " +
            "FROM OrderRecord or JOIN OrderItem oi ON or.id = oi.orderRecord.id " +
            "JOIN Product p ON oi.product.id = p.id " +
            "WHERE or.deliveryDate BETWEEN :deliveryDateAfter AND :deliveryDateBefore " +
            "GROUP BY p.id, p.name")
    List<ProductProfitDTO> findProductProfitFromDeliveryDateBetween(LocalDate deliveryDateAfter, LocalDate deliveryDateBefore);

    @Query("SELECT new pl.inz.zamowieniabackend.dtos.ProductProfitDTO(p.id, p.name, SUM(oi.quantity), SUM(oi.price * oi.quantity), SUM(p.purchasePrice * oi.quantity)) " +
            "FROM OrderRecord or JOIN OrderItem oi ON or.id = oi.orderRecord.id " +
            "JOIN Product p ON oi.product.id = p.id " +
            "WHERE or.status IN :statuses " +
            "AND or.deliveryDate BETWEEN :dateFrom AND :dateTo " +
            "GROUP BY p.id, p.name")
    List<ProductProfitDTO> findProductProfitByStatusInAndDeliveryDateBetween(@Param("statuses") Collection<OrderStatus> statuses,
                                                                             @Param("dateFrom") LocalDate dateFrom,
                                                                             @Param("dateTo") LocalDate dateTo);
}
