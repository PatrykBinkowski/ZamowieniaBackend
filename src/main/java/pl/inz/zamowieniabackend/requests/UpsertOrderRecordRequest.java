package pl.inz.zamowieniabackend.requests;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpsertOrderRecordRequest {
    private LocalDate deliveryDate;
    private Long clientId;
    private List<UpsertOrderItemRequest> orderItemList;
}
