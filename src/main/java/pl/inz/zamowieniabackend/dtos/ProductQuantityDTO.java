package pl.inz.zamowieniabackend.dtos;

import java.math.BigDecimal;

public record ProductQuantityDTO(long productId, BigDecimal quantitySum) {
}
