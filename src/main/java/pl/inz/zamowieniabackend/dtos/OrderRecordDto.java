package pl.inz.zamowieniabackend.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.inz.zamowieniabackend.entities.OrderItem;
import pl.inz.zamowieniabackend.enums.OrderStatus;

import java.sql.Date;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderRecordDto {
    private Long id;
    private Date orderDate;
    private Date deliveryDate;
    private OrderStatus status;
    private List<OrderItem> orderItemList;
    private Long clientId;
    private String clientName;
}
