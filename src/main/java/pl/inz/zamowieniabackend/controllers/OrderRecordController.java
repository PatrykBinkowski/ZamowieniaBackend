package pl.inz.zamowieniabackend.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pl.inz.zamowieniabackend.dtos.ClientOrdersDTO;
import pl.inz.zamowieniabackend.dtos.OrderRecordDTO;
import pl.inz.zamowieniabackend.entities.OrderRecord;
import pl.inz.zamowieniabackend.enums.OrderStatus;
import pl.inz.zamowieniabackend.exceptions.ExceededQuantityException;
import pl.inz.zamowieniabackend.requests.UpsertOrderRecordRequest;
import pl.inz.zamowieniabackend.services.OrderRecordService;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderRecordController {

    private final OrderRecordService orderRecordService;

    @GetMapping
    public List<OrderRecordDTO> getAll() {
        return orderRecordService.getAllOrders();
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderRecordDTO> getById(@PathVariable Long id) {
        return orderRecordService.getOrderById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/confirmed-orders-by-date")
    public ResponseEntity<Map<LocalDate, List<ClientOrdersDTO>>> getConfirmedOrdersByDate(@RequestParam(value = "dateFrom") LocalDate dateFrom, @RequestParam(value = "dateTo") LocalDate dateTo) {
        Map<LocalDate, List<ClientOrdersDTO>> result = orderRecordService.getConfirmedOrdersByDateAndClient(dateFrom, dateTo);
        return ResponseEntity.ok(result);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TRADER')")
    public ResponseEntity<String> create(@RequestBody UpsertOrderRecordRequest request) {
        OrderRecord saved;
        try {
            saved = orderRecordService.createOrderRecord(request);
        } catch (ExceededQuantityException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.CONFLICT);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }

        return ResponseEntity.created(URI.create("/api/orders/" + saved.getId())).body(saved.toString());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TRADER')")
    public ResponseEntity<String> update(@PathVariable Long id, @RequestBody UpsertOrderRecordRequest orderRecordRequest) {
        OrderRecord orderRecord;
        try {
            orderRecord = orderRecordService.updateOrderRecord(id, orderRecordRequest);
            return ResponseEntity.ok(orderRecord.toString());
        } catch (ExceededQuantityException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.CONFLICT);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}/confirm-order")
    @PreAuthorize("hasAnyRole('ADMIN', 'ACCOUNTANT', 'TRADER')")
    public ResponseEntity<OrderRecord> confirmOrder(@PathVariable Long id) {
        return ResponseEntity.ok(orderRecordService.updateOrderRecordStatus(OrderStatus.CONFIRMED, id));
    }

    @PutMapping("/{id}/cancel-order")
    @PreAuthorize("hasAnyRole('ADMIN', 'ACCOUNTANT', 'TRADER')")
    public ResponseEntity<OrderRecord> cancelOrder(@PathVariable Long id) {
        return ResponseEntity.ok(orderRecordService.updateOrderRecordStatus(OrderStatus.CANCELLED, id));
    }

    @PutMapping("/{id}/send-order")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSEMAN')")
    public ResponseEntity<OrderRecord> sendOrder(@PathVariable Long id) {
        return ResponseEntity.ok(orderRecordService.sendOrderRecord(id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TRADER')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        try {
            orderRecordService.deleteOrder(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
