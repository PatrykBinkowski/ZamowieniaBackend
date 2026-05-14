package pl.inz.zamowieniabackend.summaries;

public record ProductSalesSummary(Long id, String name, Double quantitySum, Double salePriceSum, Double purchasePriceSum) {
}
