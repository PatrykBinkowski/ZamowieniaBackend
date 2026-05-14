package pl.inz.zamowieniabackend.summaries;

public record OrderItemSummary(long id, long orderRecordId, long productId, double quantity, double price) {
}
