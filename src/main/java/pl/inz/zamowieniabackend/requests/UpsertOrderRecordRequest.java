package pl.inz.zamowieniabackend.requests;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.lang.Nullable;

import java.sql.Date;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpsertOrderRecordRequest {
    private Date deliveryDate;
    private Long clientId;
    private List<UpsertOrderItemRequest> orderItemList;
}
