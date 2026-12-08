package pl.inz.zamowieniabackend.summaries;

import java.math.BigDecimal;

public record ProductQuantitySummary(long productId, BigDecimal quantitySum) {
}
