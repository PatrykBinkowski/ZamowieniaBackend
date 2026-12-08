package pl.inz.zamowieniabackend.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.inz.zamowieniabackend.entities.OrderItem;
import pl.inz.zamowieniabackend.enums.OrderStatus;

import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderRecordDTO {
    private Long id;
    private LocalDate orderDate;
    private LocalDate deliveryDate;
    private OrderStatus status;
    private List<OrderItem> orderItemList;
    private Long clientId;
    private String clientName;
}
