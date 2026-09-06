package pl.inz.zamowieniabackend.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pl.inz.zamowieniabackend.services.ReportService;
import pl.inz.zamowieniabackend.summaries.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/summary")
    public ResponseEntity<ReportSummaryDTO> getSummary(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo) {
        return ResponseEntity.ok(reportService.getSummary(dateFrom, dateTo));
    }

    @GetMapping("/sales-by-day")
    public ResponseEntity<List<DailySalesReportDTO>> getSalesByDay(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo) {
        return ResponseEntity.ok(reportService.getSalesByDay(dateFrom, dateTo));
    }

    @GetMapping("/profit-by-day")
    public ResponseEntity<List<DailyProfitReportDTO>> getProfitByDay(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo) {
        return ResponseEntity.ok(reportService.getProfitByDay(dateFrom, dateTo));
    }

    @GetMapping("/product-profitability")
    public ResponseEntity<List<ProductProfitReportDTO>> getProductProfitability(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo) {
        return ResponseEntity.ok(reportService.getProductProfitability(dateFrom, dateTo));
    }

    @GetMapping("/most-profitable")
    public ResponseEntity<List<ProductProfitReportDTO>> getMostProfitable(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @RequestParam(defaultValue = "5") int limit) {
        return ResponseEntity.ok(reportService.getMostProfitableProducts(dateFrom, dateTo, limit));
    }

    @GetMapping("/least-profitable")
    public ResponseEntity<List<ProductProfitReportDTO>> getLeastProfitable(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @RequestParam(defaultValue = "5") int limit) {
        return ResponseEntity.ok(reportService.getLeastProfitableProducts(dateFrom, dateTo, limit));
    }

    @GetMapping("/dashboard")
    public ResponseEntity<ReportDashboardDTO> getDashboard(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo) {
        return ResponseEntity.ok(reportService.getDashboardReport(dateFrom, dateTo));
    }
}
