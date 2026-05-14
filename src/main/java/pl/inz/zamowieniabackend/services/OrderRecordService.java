package pl.inz.zamowieniabackend.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.inz.zamowieniabackend.entities.Client;
import pl.inz.zamowieniabackend.entities.OrderItem;
import pl.inz.zamowieniabackend.entities.OrderRecord;
import pl.inz.zamowieniabackend.enums.OrderStatus;
import pl.inz.zamowieniabackend.exceptions.ExceededQuantityException;
import pl.inz.zamowieniabackend.repositories.ClientRepository;
import pl.inz.zamowieniabackend.repositories.OrderItemRepository;
import pl.inz.zamowieniabackend.repositories.OrderRecordRepository;
import pl.inz.zamowieniabackend.repositories.ProductRepository;
import pl.inz.zamowieniabackend.requests.UpsertOrderItemRequest;
import pl.inz.zamowieniabackend.requests.UpsertOrderRecordRequest;

import java.sql.Date;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class OrderRecordService {
    private final ClientRepository clientRepository;
    private final ProductRepository productRepository;
    private final OrderRecordRepository orderRecordRepository;
    private final ProductCacheSingletonService productCacheSingletonService;

    @Autowired
    public OrderRecordService(ClientRepository clientRepository, ProductRepository productRepository, OrderRecordRepository orderRecordRepository, OrderItemRepository orderItemRepository, ProductCacheSingletonService productCacheSingletonService) {
        this.clientRepository = clientRepository;
        this.productRepository = productRepository;
        this.orderRecordRepository = orderRecordRepository;
        this.productCacheSingletonService = productCacheSingletonService;
    }

    @Transactional
    public OrderRecord createOrderRecord(UpsertOrderRecordRequest request, Client client) throws ExceededQuantityException {
        OrderRecord orderRecord = new OrderRecord();
        orderRecord.setClient(client);
        orderRecord.setOrderDate(Date.valueOf(LocalDate.now()));
        orderRecord.setDeliveryDate(request.getDeliveryDate());
        orderRecord.setStatus(OrderStatus.OPEN);

        if(productCacheSingletonService.checkAndDeduct(request.getOrderItemList())) {
            List<OrderItem> orderItems = new ArrayList<>();
            for(UpsertOrderItemRequest orderItem : request.getOrderItemList()) {
                OrderItem newItem = new OrderItem();
                newItem.setProduct(productRepository.getReferenceById(orderItem.getProductId()));
                newItem.setQuantity(orderItem.getQuantity());
                newItem.setPrice(orderItem.getPrice());
                newItem.setOrderRecord(orderRecord);
                orderItems.add(newItem);
            }

            try {
                orderRecordRepository.save(orderRecord);
            } catch (Exception e) {
                productCacheSingletonService.forceRefresh();
                throw e;
            }

            return orderRecord;
        } else {
            throw new ExceededQuantityException("Not enough inventory.");
        }
    }

    @Transactional
    public OrderRecord updateOrderRecord(Long id, UpsertOrderRecordRequest request) throws ExceededQuantityException {
        OrderRecord orderRecord = orderRecordRepository.findOrderRecordWithItemsById(id).orElseThrow(() -> new IllegalArgumentException("OrderRecord not found"));
        if(!orderRecord.getClient().getId().equals(request.getClientId())) {
            orderRecord.setClient(clientRepository.findById(request.getClientId()).orElseThrow(() -> new IllegalArgumentException("Client not found")));
        }
        orderRecord.setDeliveryDate(request.getDeliveryDate());

        Map<Long, OrderItem> orderItemsById = orderRecord.getOrderItemList().stream().collect(java.util.stream.Collectors.toMap(OrderItem::getId, orderItem -> orderItem));
        List<UpsertOrderItemRequest> upsertOrderItemRequests = new ArrayList<>();
        Set<Long> orderItemIdsInRequest = new HashSet<>();

        for(UpsertOrderItemRequest upsertOrderItemRequest : request.getOrderItemList()) {
            if(upsertOrderItemRequest.getQuantity() == null || upsertOrderItemRequest.getPrice() == null || upsertOrderItemRequest.getProductId() == null) throw new IllegalArgumentException("Invalid request");
            if(upsertOrderItemRequest.getOrderItemId() == null) {
                OrderItem newItem = new OrderItem();
                newItem.setProduct(productRepository.getReferenceById(upsertOrderItemRequest.getProductId()));
                newItem.setQuantity(upsertOrderItemRequest.getQuantity());
                newItem.setPrice(upsertOrderItemRequest.getPrice());
                newItem.setOrderRecord(orderRecord);
                orderRecord.getOrderItemList().add(newItem);
                upsertOrderItemRequests.add(upsertOrderItemRequest);
            } else {
                OrderItem orderItem = orderItemsById.get(upsertOrderItemRequest.getOrderItemId());
                if(orderItem == null) throw new IllegalArgumentException("OrderItem not found");
                if(upsertOrderItemRequest.getQuantity() - orderItem.getQuantity() > 0) {
                    UpsertOrderItemRequest diffRequest = new UpsertOrderItemRequest(
                            upsertOrderItemRequest.getOrderItemId(),
                            upsertOrderItemRequest.getQuantity() - orderItem.getQuantity(),
                            upsertOrderItemRequest.getPrice(),
                            upsertOrderItemRequest.getProductId()
                    );
                    upsertOrderItemRequests.add(diffRequest);
                }
                orderItem.setQuantity(upsertOrderItemRequest.getQuantity());
                orderItem.setPrice(upsertOrderItemRequest.getPrice());
            }
            orderItemIdsInRequest.add(upsertOrderItemRequest.getOrderItemId());
        }
        orderRecord.getOrderItemList().removeIf(orderItem -> orderItem.getId() != null && !orderItemIdsInRequest.contains(orderItem.getId()));

        if(productCacheSingletonService.checkAndDeduct(upsertOrderItemRequests)) {
            OrderRecord orderRecordToUpdate = orderRecordRepository.save(orderRecord);
            return orderRecordToUpdate;
        } else {
            throw new ExceededQuantityException("Not enough inventory.");
        }
    }

    public Map<Date, Map<Client, List<OrderRecord>>> getConfirmedOrdersByDateAndClient(Date dateFrom, Date dateTo) {
        List<OrderRecord> confirmedOrders = orderRecordRepository.findConfirmedByDeliveryDateBetween(dateFrom, dateTo);
        Map<Client, List<OrderRecord>> recordsByClient = confirmedOrders.stream()
                .collect(Collectors.groupingBy(OrderRecord::getClient));
        return confirmedOrders.stream()
                .collect(Collectors.groupingBy(OrderRecord::getDeliveryDate, Collectors.groupingBy(OrderRecord::getClient, Collectors.toList())));
    }



}
