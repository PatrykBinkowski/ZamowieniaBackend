package pl.inz.zamowieniabackend.requests;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.lang.Nullable;

import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpsertOrderItemRequest {
    private Long orderItemId;
    private Double quantity;
    private Double price;
    private Long productId;

    @JsonProperty("orderItemId")
    public void setOrderItemId(Object value) {
        if (value == null) {
            this.orderItemId = null;
            return;
        }
        if (value instanceof Number) {
            this.orderItemId = ((Number) value).longValue();
        } else if (value instanceof String) {
            try {
                this.orderItemId = Long.parseLong((String) value);
            } catch (NumberFormatException ignored) {}
        } else if (value instanceof Map) {
            Map<?, ?> map = (Map<?, ?>) value;
            Object id = map.get("id");
            if (id instanceof Number) {
                this.orderItemId = ((Number) id).longValue();
            } else if (id instanceof String) {
                try {
                    this.orderItemId = Long.parseLong((String) id);
                } catch (NumberFormatException ignored) {}
            }
        }
    }
}
