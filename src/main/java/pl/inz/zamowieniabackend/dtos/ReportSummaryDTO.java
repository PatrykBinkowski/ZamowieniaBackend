package pl.inz.zamowieniabackend.dtos;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReportSummaryDTO {

    private LocalDate dateFrom;
    private LocalDate dateTo;
    private BigDecimal totalSales;
    private BigDecimal totalProfit;
    private int orderCount;

}
