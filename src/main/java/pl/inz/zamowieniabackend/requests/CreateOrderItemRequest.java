package pl.inz.zamowieniabackend.requests;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CreateOrderItemRequest {
    private Integer quantity;
    private Double price;
    private Long productId;
    private Long orderRecordId;
}
