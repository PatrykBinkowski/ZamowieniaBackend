package pl.inz.zamowieniabackend.controllers;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.inz.zamowieniabackend.entities.Client;
import pl.inz.zamowieniabackend.entities.OrderProduct;
import pl.inz.zamowieniabackend.entities.OrderRecord;
import pl.inz.zamowieniabackend.repositories.ClientRepository;
import pl.inz.zamowieniabackend.repositories.OrderRecordRepository;

import java.net.URI;
import java.sql.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderRecordController {

    private final OrderRecordRepository orderRecordRepository;
    private final ClientRepository clientRepository;

    @Data
    @AllArgsConstructor
    static class OrderRecordDto {
        private Long id;
        private Date date;
        private List<OrderProduct> orderProductList;
        private Long clientId;
        private String clientName;
    }

    private OrderRecordDto toDto(OrderRecord or) {
        Client c = or.getClient();
        Long clientId = c != null ? c.getId() : null;
        String clientName = c != null ? c.getCompanyName() : null;
        return new OrderRecordDto(
                or.getId(),
                or.getDate(),
                or.getOrderProductList(),
                clientId,
                clientName
        );
    }

    @GetMapping
    public List<OrderRecordDto> getAll() {
        return orderRecordRepository.findAll()
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderRecordDto> getById(@PathVariable Long id) {
        return orderRecordRepository.findById(id)
                .map(or -> ResponseEntity.ok(toDto(or)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<OrderRecord> create(@RequestBody OrderRecord orderRecord) {
        // If client is present with ID only, ensure it is attached
        if (orderRecord.getClient() != null && orderRecord.getClient().getId() != null) {
            Optional<Client> clientOpt = clientRepository.findById(orderRecord.getClient().getId());
            if (clientOpt.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }
            orderRecord.setClient(clientOpt.get());
        }
        OrderRecord saved = orderRecordRepository.save(orderRecord);
        return ResponseEntity.created(URI.create("/api/orders/" + saved.getId())).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<OrderRecord> update(@PathVariable Long id, @RequestBody OrderRecord orderRecord) {
        return orderRecordRepository.findById(id)
                .map(existing -> {
                    orderRecord.setId(existing.getId());
                    if (orderRecord.getClient() != null && orderRecord.getClient().getId() != null) {
                        clientRepository.findById(orderRecord.getClient().getId())
                                .ifPresent(orderRecord::setClient);
                    }
                    OrderRecord saved = orderRecordRepository.save(orderRecord);
                    return ResponseEntity.ok(saved);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!orderRecordRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        orderRecordRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
