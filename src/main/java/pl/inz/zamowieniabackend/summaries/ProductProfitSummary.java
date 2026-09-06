package pl.inz.zamowieniabackend.summaries;

public record ProductProfitSummary(
        Long productId,
        String productName,
        Double quantitySold,
        Double revenue,
        Double cost,
        Double profit) {
}
