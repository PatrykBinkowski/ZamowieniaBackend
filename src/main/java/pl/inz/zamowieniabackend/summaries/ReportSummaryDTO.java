package pl.inz.zamowieniabackend.summaries;

import java.math.BigDecimal;
import java.util.Date;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReportSummaryDTO {

    private Date dateFrom;
    private Date dateTo;
    private BigDecimal totalSales;
    private BigDecimal totalProfit;
    private int orderCount;

}
