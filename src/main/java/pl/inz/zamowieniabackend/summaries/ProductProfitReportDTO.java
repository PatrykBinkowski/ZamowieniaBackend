package pl.inz.zamowieniabackend.summaries;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProductProfitReportDTO {

    private int productId;
    private String productName;
    private int quantitySold;
    private BigDecimal revenue;
    private BigDecimal cost;
    private BigDecimal profit;

}
