package pl.inz.zamowieniabackend.dtos;

import pl.inz.zamowieniabackend.entities.Client;
import pl.inz.zamowieniabackend.entities.OrderRecord;

import java.util.List;

public record ClientOrdersDTO(Client client, List<OrderRecord> orders) {
}
