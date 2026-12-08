package pl.inz.zamowieniabackend.entities;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Getter
@Setter
@RequiredArgsConstructor
@ToString(exclude = {"orderRecord", "product"})
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private BigDecimal quantity;
    private BigDecimal price;

    @ManyToOne(cascade = CascadeType.MERGE)
    private Product product;
    @ManyToOne(cascade = CascadeType.MERGE)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private OrderRecord orderRecord;
}
