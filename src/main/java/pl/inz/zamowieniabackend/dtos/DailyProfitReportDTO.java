package pl.inz.zamowieniabackend.dtos;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DailyProfitReportDTO {
    private LocalDate date;
    private BigDecimal profit;
}
