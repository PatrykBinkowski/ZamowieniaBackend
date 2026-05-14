package pl.inz.zamowieniabackend.controllers;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.inz.zamowieniabackend.entities.Client;
import pl.inz.zamowieniabackend.entities.OrderItem;
import pl.inz.zamowieniabackend.entities.OrderRecord;
import pl.inz.zamowieniabackend.enums.OrderStatus;
import pl.inz.zamowieniabackend.exceptions.ExceededQuantityException;
import pl.inz.zamowieniabackend.repositories.ClientRepository;
import pl.inz.zamowieniabackend.repositories.OrderItemRepository;
import pl.inz.zamowieniabackend.repositories.OrderRecordRepository;
import pl.inz.zamowieniabackend.requests.UpsertOrderRecordRequest;
import pl.inz.zamowieniabackend.services.OrderRecordService;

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
    private final OrderRecordService orderRecordService;

    @Data
    @AllArgsConstructor
    static class OrderRecordDto {
        private Long id;
        private Date orderDate;
        private Date deliveryDate;
        private OrderStatus status;
        private List<OrderItem> orderItemList;
        private Long clientId;
        private String clientName;
    }

    private OrderRecordDto toDto(OrderRecord or) {
        Client c = or.getClient();
        Long clientId = c != null ? c.getId() : null;
        String clientName = c != null ? c.getCompanyName() : null;
        return new OrderRecordDto(
                or.getId(),
                or.getOrderDate(),
                or.getDeliveryDate(),
                or.getStatus(),
                or.getOrderItemList(),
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
    public ResponseEntity<String> create(@RequestBody UpsertOrderRecordRequest request) {
        // Map basic fields
        System.out.println(request);

        if (request.getClientId() == null || request.getOrderItemList() == null || request.getOrderItemList().isEmpty() || request.getDeliveryDate() == null) {
            return ResponseEntity.badRequest().build();
        }

        Optional<Client> clientOpt = clientRepository.findById(request.getClientId());
        if (clientOpt.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        OrderRecord saved;
        try {
            saved = orderRecordService.createOrderRecord(request, clientOpt.get());
        } catch (ExceededQuantityException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.CONFLICT);
        }

        return ResponseEntity.created(URI.create("/api/orders/" + saved.getId())).body(saved.toString());
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> update(@PathVariable Long id, @RequestBody UpsertOrderRecordRequest orderRecordRequest) {
        if (orderRecordRequest.getClientId() == null || orderRecordRequest.getOrderItemList() == null || orderRecordRequest.getOrderItemList().isEmpty() || orderRecordRequest.getDeliveryDate() == null) {
            return ResponseEntity.badRequest().build();
        }
        OrderRecord orderRecord;
        try {
            orderRecord = orderRecordService.updateOrderRecord(id, orderRecordRequest);
            return ResponseEntity.ok(orderRecord.toString());
        } catch (ExceededQuantityException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.CONFLICT);
        }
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
