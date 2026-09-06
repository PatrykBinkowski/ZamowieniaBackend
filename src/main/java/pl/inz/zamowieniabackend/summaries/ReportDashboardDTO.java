package pl.inz.zamowieniabackend.summaries;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReportDashboardDTO {

    private Date dateFrom;
    private Date dateTo;
    private BigDecimal totalSales;
    private BigDecimal totalProfit;
    private int orderCount;
    private List<DailySalesReportDTO> salesByDay;
    private List<ProductProfitReportDTO> mostProfitableProducts;

}
