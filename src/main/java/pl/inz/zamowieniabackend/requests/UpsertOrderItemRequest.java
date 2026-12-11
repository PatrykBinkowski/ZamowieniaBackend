package pl.inz.zamowieniabackend.requests;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpsertOrderItemRequest {
    private Long orderItemId;
    private BigDecimal quantity;
    private BigDecimal price;
    private Long productId;
}
