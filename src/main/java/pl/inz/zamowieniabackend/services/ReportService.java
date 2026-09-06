package pl.inz.zamowieniabackend.services;

import pl.inz.zamowieniabackend.summaries.*;

import java.time.LocalDate;
import java.util.List;

public interface ReportService {

    void validateDateRange(LocalDate dateFrom, LocalDate dateTo);

    ReportSummaryDTO getSummary(LocalDate dateFrom, LocalDate dateTo);

    List<DailySalesReportDTO> getSalesByDay(LocalDate dateFrom, LocalDate dateTo);

    List<DailyProfitReportDTO> getProfitByDay(LocalDate dateFrom, LocalDate dateTo);

    List<ProductProfitReportDTO> getProductProfitability(LocalDate dateFrom, LocalDate dateTo);

    List<ProductProfitReportDTO> getMostProfitableProducts(LocalDate dateFrom, LocalDate dateTo, int limit);

    List<ProductProfitReportDTO> getLeastProfitableProducts(LocalDate dateFrom, LocalDate dateTo, int limit);

    ReportDashboardDTO getDashboardReport(LocalDate dateFrom, LocalDate dateTo);
}
