package pl.inz.zamowieniabackend.dtos;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ProductDailySalesDTO(LocalDate date, BigDecimal quantity, BigDecimal price) {
}
