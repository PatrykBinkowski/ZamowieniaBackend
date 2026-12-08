package pl.inz.zamowieniabackend.summaries;

import java.math.BigDecimal;

public record ProductSalesSummary(Long id, String name, BigDecimal soldQuantitySum, BigDecimal salePriceSum, BigDecimal purchasePriceSum) {
}
