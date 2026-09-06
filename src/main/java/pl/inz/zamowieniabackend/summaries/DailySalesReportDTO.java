package pl.inz.zamowieniabackend.summaries;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DailySalesReportDTO {
    private LocalDate date;
    private BigDecimal sales;
    private int orderCount;
}
