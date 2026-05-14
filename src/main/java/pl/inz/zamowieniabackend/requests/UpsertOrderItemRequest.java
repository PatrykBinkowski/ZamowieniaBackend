package pl.inz.zamowieniabackend.requests;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.lang.Nullable;

@Data
@AllArgsConstructor
public class UpsertOrderItemRequest {
    private Long orderItemId;
    private Double quantity;
    private Double price;
    private Long productId;
}
