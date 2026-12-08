package pl.inz.zamowieniabackend.entities;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Getter
@Setter
@ToString
@RequiredArgsConstructor
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String description;
    private BigDecimal purchasePrice;
    private BigDecimal margin;
    private String unit;
    private String category;
    private BigDecimal inventoryQuantity;
    private LocalDate purchaseDate;

    @JsonProperty("isActive")
    private boolean isActive = true;
}
