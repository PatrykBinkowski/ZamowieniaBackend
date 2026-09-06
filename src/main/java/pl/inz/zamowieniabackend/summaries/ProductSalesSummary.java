package pl.inz.zamowieniabackend.summaries;

public record ProductSalesSummary(Long id, String name, Double soldQuantitySum, Double salePriceSum, Double purchasePriceSum) {
}
