package pl.inz.zamowieniabackend.entities;

import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;

import java.sql.Date;
import java.util.List;

@Entity
@Data
@ToString(exclude = {"client", "orderProductList"})
public class OrderRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(cascade = CascadeType.MERGE, fetch = FetchType.LAZY)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private Client client;

    @OneToMany(mappedBy = "orderRecord", fetch = FetchType.EAGER)
    private List<OrderProduct> orderProductList;

    private Date date;
}
