package pl.inz.zamowieniabackend.summaries;

import java.math.BigDecimal;

public record OrderItemSummary(long id, long orderRecordId, long productId, BigDecimal quantity, BigDecimal price) {
}
