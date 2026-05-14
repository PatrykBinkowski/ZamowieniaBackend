package pl.inz.zamowieniabackend.requests;


import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.lang.Nullable;

import java.sql.Date;
import java.util.List;

@Data
@AllArgsConstructor
public class UpsertOrderRecordRequest {
    private Date deliveryDate;
    private Long clientId;
    private List<UpsertOrderItemRequest> orderItemList;
}
