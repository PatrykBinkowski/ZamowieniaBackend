package pl.inz.zamowieniabackend.controllers;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import pl.inz.zamowieniabackend.entities.Client;
import pl.inz.zamowieniabackend.entities.OrderItem;
import pl.inz.zamowieniabackend.entities.OrderRecord;
import pl.inz.zamowieniabackend.repositories.ClientRepository;
import pl.inz.zamowieniabackend.repositories.OrderItemRepository;
import pl.inz.zamowieniabackend.repositories.OrderRecordRepository;
import pl.inz.zamowieniabackend.services.OrderItemService;
import pl.inz.zamowieniabackend.requests.CreateOrderRecordRequest;
import pl.inz.zamowieniabackend.requests.CreateOrderItemRequest;

import java.net.URI;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderRecordController {

    private final OrderRecordRepository orderRecordRepository;
    private final ClientRepository clientRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderItemService orderItemService;

    @Data
    @AllArgsConstructor
    static class OrderRecordDto {
        private Long id;
        private Date orderDate;
        private Date deliveryDate;
        private boolean delivered;
        private boolean cancelled;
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
                or.isDelivered(),
                or.isCancelled(),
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
    @Transactional
    public ResponseEntity<OrderRecord> create(@RequestBody CreateOrderRecordRequest request) {
        // Map basic fields
        System.out.println(request);
        OrderRecord orderRecord = new OrderRecord();
        orderRecord.setOrderDate(request.getOrderDate());
        orderRecord.setDeliveryDate(request.getDeliveryDate());
        orderRecord.setDelivered(request.isDelivered());
        orderRecord.setCancelled(request.isCancelled());

        if (request.getClientId() == null) {
            return ResponseEntity.badRequest().build();
        }

        Optional<Client> clientOpt = clientRepository.findById(request.getClientId());
        if (clientOpt.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        orderRecord.setClient(clientOpt.get());

        // Save parent order first (children handled separately)
        OrderRecord saved = orderRecordRepository.save(orderRecord);

        // Persist each OrderItem from request
        List<CreateOrderItemRequest> incomingItems = request.getOrderItemList();

        if(incomingItems == null || incomingItems.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        List<OrderItem> persisted = new ArrayList<>(incomingItems.size());
        for (CreateOrderItemRequest itemReq : incomingItems) {
            if (itemReq == null) continue;
            try {
                if (itemReq.getProductId() != null) {
                    OrderItem savedOp = orderItemService.createFromIds(
                            itemReq.getQuantity(),
                            itemReq.getPrice(),
                            itemReq.getProductId(),
                            saved.getId()
                    );
                    persisted.add(savedOp);
                } else {
                    return ResponseEntity.badRequest().build();
                }
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().build();
            }
        }
        saved.setOrderItemList(persisted);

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
