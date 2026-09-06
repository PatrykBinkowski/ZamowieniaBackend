package pl.inz.zamowieniabackend.entities;

import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;
import pl.inz.zamowieniabackend.enums.OrderStatus;

import java.sql.Date;
import java.util.List;

@Entity
@Data
@ToString(exclude = {"client", "orderItemList"})
public class OrderRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(cascade = CascadeType.MERGE, fetch = FetchType.LAZY)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private Client client;

    @OneToMany(mappedBy = "orderRecord", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> orderItemList;

    private Date orderDate;

    private Date deliveryDate;

    private OrderStatus status;
}
