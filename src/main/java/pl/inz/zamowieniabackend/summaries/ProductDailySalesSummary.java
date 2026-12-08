package pl.inz.zamowieniabackend.summaries;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ProductDailySalesSummary(LocalDate date, BigDecimal quantity, BigDecimal price){
}
