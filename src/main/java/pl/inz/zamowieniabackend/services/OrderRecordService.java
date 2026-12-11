package pl.inz.zamowieniabackend.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.inz.zamowieniabackend.dtos.ClientOrdersDTO;
import pl.inz.zamowieniabackend.dtos.OrderRecordDTO;
import pl.inz.zamowieniabackend.entities.Client;
import pl.inz.zamowieniabackend.entities.OrderItem;
import pl.inz.zamowieniabackend.entities.OrderRecord;
import pl.inz.zamowieniabackend.entities.Product;
import pl.inz.zamowieniabackend.enums.OrderStatus;
import pl.inz.zamowieniabackend.exceptions.ExceededQuantityException;
import pl.inz.zamowieniabackend.repositories.ClientRepository;
import pl.inz.zamowieniabackend.repositories.OrderItemRepository;
import pl.inz.zamowieniabackend.repositories.OrderRecordRepository;
import pl.inz.zamowieniabackend.repositories.ProductRepository;
import pl.inz.zamowieniabackend.requests.UpsertOrderItemRequest;
import pl.inz.zamowieniabackend.requests.UpsertOrderRecordRequest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toMap;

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
    public OrderRecord createOrderRecord(UpsertOrderRecordRequest request) throws ExceededQuantityException {
        if (request.getClientId() == null || request.getOrderItemList() == null || request.getOrderItemList().isEmpty() || request.getDeliveryDate() == null) {
            throw new IllegalArgumentException("Invalid order record request");
        }

        Client client = clientRepository.findById(request.getClientId())
                .orElseThrow(() -> new IllegalArgumentException("Client not found"));

        for(UpsertOrderItemRequest orderItem : request.getOrderItemList()) {
            if(orderItem.getProductId() == null) throw new IllegalArgumentException("Product ID is required");
            if(orderItem.getQuantity() == null || orderItem.getQuantity().compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException("Invalid quantity for product " + orderItem.getProductId());
            if(orderItem.getPrice() == null || orderItem.getPrice().compareTo(BigDecimal.ZERO) < 0) throw new IllegalArgumentException("Invalid price for product " + orderItem.getProductId());
        }

        List<Long> productIds = request.getOrderItemList().stream()
            .map(UpsertOrderItemRequest::getProductId).collect(Collectors.toList());
        if(productRepository.countByIdIn(productIds) != productIds.size()) {
            throw new IllegalArgumentException("One or more products not found");
        }

        OrderRecord orderRecord = new OrderRecord();
        orderRecord.setClient(client);
        orderRecord.setOrderDate(LocalDate.now());
        orderRecord.setDeliveryDate(request.getDeliveryDate());
        orderRecord.setStatus(OrderStatus.OPEN);

        List<OrderItem> orderItems = new ArrayList<>();
        for(UpsertOrderItemRequest orderItem : request.getOrderItemList()) {
            OrderItem newItem = new OrderItem();
            newItem.setProduct(productRepository.getReferenceById(orderItem.getProductId()));
            newItem.setQuantity(orderItem.getQuantity());
            newItem.setPrice(orderItem.getPrice());
            newItem.setOrderRecord(orderRecord);
            orderItems.add(newItem);
        }
        orderRecord.setOrderItemList(orderItems);

        if(!productCacheSingletonService.checkAndDeduct(request.getOrderItemList())) {
            throw new ExceededQuantityException("Not enough inventory.");
        }

        orderRecordRepository.save(orderRecord);

        return orderRecord;
    }

    @Transactional
    public OrderRecord updateOrderRecordStatus(OrderStatus orderStatus, long orderRecordId) {
        if (orderStatus == null) {
            throw new IllegalArgumentException("Invalid order record status.");
        }
        OrderRecord orderRecord = orderRecordRepository.findById(orderRecordId).orElseThrow(() -> new IllegalArgumentException(String.format("Order record of id: %d not found.",  orderRecordId)));
        orderRecord.setStatus(orderStatus);
        return orderRecordRepository.save(orderRecord);
    }

    @Transactional
    public OrderRecord sendOrderRecord(long orderRecordId) {
        OrderRecord orderRecord = orderRecordRepository.findOrderRecordWithItemsAndProductsById(orderRecordId).orElseThrow(() -> new IllegalArgumentException(String.format("Order record of id: %d not found.",  orderRecordId)));
        if (orderRecord.getStatus() != OrderStatus.CONFIRMED) {
            throw new IllegalArgumentException("Order record not yet confirmed.");
        }

        Set<Product> products = new HashSet<>();

        for(OrderItem orderItem : orderRecord.getOrderItemList()) {
            Product product = orderItem.getProduct();
            product.setInventoryQuantity(product.getInventoryQuantity().subtract(orderItem.getQuantity()));
            products.add(product);
        }
        productRepository.saveAll(products);
        orderRecord.setStatus(OrderStatus.DELIVERED);
        return orderRecordRepository.save(orderRecord);
    }

    public List<OrderRecordDTO> getAllOrders() {
        return orderRecordRepository.findAll()
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public Optional<OrderRecordDTO> getOrderById(Long id) {
        return orderRecordRepository.findById(id).map(this::toDto);
    }

    @Transactional
    public void deleteOrder(Long id) {
        OrderRecord orderRecord = orderRecordRepository.findOrderRecordWithItemsAndClientById(id)
                .orElseThrow(() -> new IllegalArgumentException("OrderRecord not found"));

        if (orderRecord.getOrderItemList() != null && !orderRecord.getOrderItemList().isEmpty()) {
            List<UpsertOrderItemRequest> restoreRequests = orderRecord.getOrderItemList().stream()
                    .map(item -> new UpsertOrderItemRequest(item.getId(), item.getQuantity(), item.getPrice(), item.getProduct().getId()))
                    .collect(Collectors.toList());
            productCacheSingletonService.restore(restoreRequests);
        }

        orderRecordRepository.deleteById(id);
    }

    private OrderRecordDTO toDto(OrderRecord or) {
        Client c = or.getClient();
        Long clientId = c != null ? c.getId() : null;
        String clientName = c != null ? c.getCompanyName() : null;
        return new OrderRecordDTO(
                or.getId(),
                or.getOrderDate(),
                or.getDeliveryDate(),
                or.getStatus(),
                or.getOrderItemList(),
                clientId,
                clientName
        );
    }

    @Transactional
    public OrderRecord updateOrderRecord(Long id, UpsertOrderRecordRequest request) throws ExceededQuantityException {
        if (request.getClientId() == null || request.getOrderItemList() == null || request.getOrderItemList().isEmpty() || request.getDeliveryDate() == null) {
            throw new IllegalArgumentException("Invalid order record request");
        }

        OrderRecord orderRecord = orderRecordRepository.findOrderRecordWithItemsAndClientById(id).orElseThrow(() -> new IllegalArgumentException("OrderRecord not found"));
        if(!orderRecord.getClient().getId().equals(request.getClientId())) {
            orderRecord.setClient(clientRepository.findById(request.getClientId()).orElseThrow(() -> new IllegalArgumentException("Client not found")));
        }
        orderRecord.setDeliveryDate(request.getDeliveryDate());

        Map<Long, OrderItem> orderItemsById = orderRecord.getOrderItemList().stream().collect(toMap(OrderItem::getId, orderItem -> orderItem));
        List<UpsertOrderItemRequest> upsertOrderItemRequests = new ArrayList<>();
        Set<Long> orderItemIdsInRequest = new HashSet<>();

        for(UpsertOrderItemRequest upsertOrderItemRequest : request.getOrderItemList()) {
            if(upsertOrderItemRequest.getQuantity() == null || upsertOrderItemRequest.getPrice() == null || upsertOrderItemRequest.getProductId() == null) throw new IllegalArgumentException("Invalid request");
            if(upsertOrderItemRequest.getOrderItemId() == -1) {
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
                BigDecimal diff = upsertOrderItemRequest.getQuantity().subtract(orderItem.getQuantity());
                if(diff.compareTo(BigDecimal.ZERO) > 0) {
                    UpsertOrderItemRequest diffRequest = new UpsertOrderItemRequest(
                            upsertOrderItemRequest.getOrderItemId(),
                            diff,
                            upsertOrderItemRequest.getPrice(),
                            upsertOrderItemRequest.getProductId()
                    );
                    upsertOrderItemRequests.add(diffRequest);
                } else if(diff.compareTo(BigDecimal.ZERO) < 0) {
                    productCacheSingletonService.restore(List.of(new UpsertOrderItemRequest(
                            upsertOrderItemRequest.getOrderItemId(),
                            diff.negate(),
                            upsertOrderItemRequest.getPrice(),
                            upsertOrderItemRequest.getProductId()
                    )));
                }
                orderItem.setQuantity(upsertOrderItemRequest.getQuantity());
                orderItem.setPrice(upsertOrderItemRequest.getPrice());
            }
            orderItemIdsInRequest.add(upsertOrderItemRequest.getOrderItemId());
        }
        List<OrderItem> removedItems = orderRecord.getOrderItemList().stream()
                .filter(orderItem -> orderItem.getId() != null && !orderItemIdsInRequest.contains(orderItem.getId()))
                .collect(Collectors.toList());

        if(!removedItems.isEmpty()) {
            List<UpsertOrderItemRequest> restoreRequests = removedItems.stream()
                    .map(item -> new UpsertOrderItemRequest(item.getId(), item.getQuantity(), item.getPrice(), item.getProduct().getId()))
                    .collect(Collectors.toList());
            productCacheSingletonService.restore(restoreRequests);
        }

        orderRecord.getOrderItemList().removeIf(orderItem -> orderItem.getId() != null && !orderItemIdsInRequest.contains(orderItem.getId()));

        if(!productCacheSingletonService.checkAndDeduct(upsertOrderItemRequests)) {
            throw new ExceededQuantityException("Not enough inventory.");
        }

        return orderRecordRepository.save(orderRecord);
    }

    public Map<LocalDate, List<ClientOrdersDTO>> getConfirmedOrdersByDateAndClient(LocalDate dateFrom, LocalDate dateTo) {
        System.out.println(dateFrom + " " + dateTo);
        List<OrderRecord> confirmedOrders = orderRecordRepository.findConfirmedByDeliveryDateBetween(dateFrom, dateTo);
        System.out.println(confirmedOrders);
        return confirmedOrders.stream()
                .collect(Collectors.groupingBy(OrderRecord::getDeliveryDate))
                .entrySet().stream()
                .collect(toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().stream()
                                .collect(Collectors.groupingBy(OrderRecord::getClient))
                                .entrySet().stream()
                                .map(e -> new ClientOrdersDTO(e.getKey(), e.getValue()))
                                .collect(Collectors.toList())
                ));
    }

}
