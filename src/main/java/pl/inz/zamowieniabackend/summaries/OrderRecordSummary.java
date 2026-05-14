package pl.inz.zamowieniabackend.summaries;

import pl.inz.zamowieniabackend.enums.OrderStatus;

import java.util.Date;

public record OrderRecordSummary(Long id, Long clientId, Date orderDate, Date deliveryDate, OrderStatus status) {
}
