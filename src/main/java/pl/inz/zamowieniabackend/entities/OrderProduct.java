package pl.inz.zamowieniabackend.entities;

import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;

@Entity
@Data
@ToString(exclude = {"orderRecord", "product"})
public class OrderProduct {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer amount;
    private Double price;

    @ManyToOne(cascade = CascadeType.MERGE)
    private Product product;
    @ManyToOne(cascade = CascadeType.MERGE)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private OrderRecord orderRecord;
}
