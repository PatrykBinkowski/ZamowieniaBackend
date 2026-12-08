package pl.inz.zamowieniabackend.summaries;

import java.math.BigDecimal;

public record ProductProfitSummary(
        Long productId,
        String productName,
        BigDecimal quantitySold,
        BigDecimal revenue,
        BigDecimal cost) {
}
