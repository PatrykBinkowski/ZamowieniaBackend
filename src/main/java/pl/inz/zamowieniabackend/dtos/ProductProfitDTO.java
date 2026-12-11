package pl.inz.zamowieniabackend.dtos;

import java.math.BigDecimal;

public record ProductProfitDTO(
        Long productId,
        String productName,
        BigDecimal quantitySold,
        BigDecimal revenue,
        BigDecimal cost) {
}
