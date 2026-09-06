package pl.inz.zamowieniabackend.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.inz.zamowieniabackend.dtos.ClientOrdersDTO;
import pl.inz.zamowieniabackend.dtos.OrderRecordDto;
import pl.inz.zamowieniabackend.entities.OrderRecord;
import pl.inz.zamowieniabackend.exceptions.ExceededQuantityException;
import pl.inz.zamowieniabackend.requests.UpsertOrderRecordRequest;
import pl.inz.zamowieniabackend.services.OrderRecordService;

import java.net.URI;
import java.sql.Date;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderRecordController {

    private final OrderRecordService orderRecordService;

    @GetMapping
    public List<OrderRecordDto> getAll() {
        return orderRecordService.getAllOrders();
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderRecordDto> getById(@PathVariable Long id) {
        return orderRecordService.getOrderById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/confirmed-orders-by-date")
    public ResponseEntity<Map<Date, List<ClientOrdersDTO>>> getConfirmedOrdersByDate(@RequestParam(value = "dateFrom") Date dateFrom, @RequestParam(value = "dateTo") Date dateTo) {
        Map<Date, List<ClientOrdersDTO>> result = orderRecordService.getConfirmedOrdersByDateAndClient(dateFrom, dateTo);
        return ResponseEntity.ok(result);
    }

    @PostMapping
    public ResponseEntity<String> create(@RequestBody UpsertOrderRecordRequest request) {
        System.out.println(request);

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
    public ResponseEntity<String> update(@PathVariable Long id, @RequestBody UpsertOrderRecordRequest orderRecordRequest) {
        System.out.println(orderRecordRequest);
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

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        try {
            orderRecordService.deleteOrder(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
