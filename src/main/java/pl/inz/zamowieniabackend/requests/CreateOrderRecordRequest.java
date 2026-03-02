package pl.inz.zamowieniabackend.requests;


import lombok.AllArgsConstructor;
import lombok.Data;

import java.sql.Date;
import java.util.List;

@Data
@AllArgsConstructor
public class CreateOrderRecordRequest {
    private Date orderDate;

    private Date deliveryDate;

    private boolean delivered;

    private boolean cancelled;

    private Long clientId;

    private List<CreateOrderItemRequest> orderItemList;
}
