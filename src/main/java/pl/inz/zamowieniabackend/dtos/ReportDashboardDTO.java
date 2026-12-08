package pl.inz.zamowieniabackend.dtos;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReportDashboardDTO {

    private LocalDate dateFrom;
    private LocalDate dateTo;
    private BigDecimal totalSales;
    private BigDecimal totalProfit;
    private int orderCount;
    private BigDecimal pendingSales;
    private int pendingOrderCount;
    private List<DailySalesReportDTO> salesByDay;
    private List<ProductProfitReportDTO> mostProfitableProducts;

}
