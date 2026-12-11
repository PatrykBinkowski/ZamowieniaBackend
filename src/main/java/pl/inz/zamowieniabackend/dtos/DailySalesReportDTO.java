package pl.inz.zamowieniabackend.dtos;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DailySalesReportDTO {
    private LocalDate date;
    private BigDecimal confirmedSales;
    private int confirmedOrderCount;
    private BigDecimal pendingSales;
    private int pendingOrderCount;
}
