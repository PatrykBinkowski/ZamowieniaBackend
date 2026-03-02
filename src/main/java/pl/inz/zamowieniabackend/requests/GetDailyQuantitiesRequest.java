package pl.inz.zamowieniabackend.requests;


import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetDailyQuantitiesRequest {
    private Double price;
    private Double quantity;
}
