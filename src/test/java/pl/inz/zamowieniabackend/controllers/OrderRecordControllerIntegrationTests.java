package pl.inz.zamowieniabackend.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import pl.inz.zamowieniabackend.entities.Client;
import pl.inz.zamowieniabackend.entities.OrderItem;
import pl.inz.zamowieniabackend.entities.OrderRecord;
import pl.inz.zamowieniabackend.entities.Product;
import pl.inz.zamowieniabackend.enums.OrderStatus;
import pl.inz.zamowieniabackend.repositories.ClientRepository;
import pl.inz.zamowieniabackend.repositories.OrderRecordRepository;
import pl.inz.zamowieniabackend.repositories.ProductRepository;
import pl.inz.zamowieniabackend.requests.UpsertOrderItemRequest;
import pl.inz.zamowieniabackend.requests.UpsertOrderRecordRequest;
import pl.inz.zamowieniabackend.services.ProductCacheSingletonService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@WithMockUser(username = "admin", roles = {"ADMIN"})
class OrderRecordControllerIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRecordRepository orderRecordRepository;

    @Autowired
    private ProductCacheSingletonService productCacheSingletonService;

    private Client testClient;
    private Product testProduct;

    @BeforeEach
    void setUp() {
        testClient = new Client();
        testClient.setCompanyName("Order Test Client");
        testClient = clientRepository.save(testClient);

        testProduct = new Product();
        testProduct.setName("Order Test Product");
        testProduct.setInventoryQuantity(BigDecimal.valueOf(100.0));
        testProduct.setPurchasePrice(BigDecimal.valueOf(10.0));
        testProduct.setMargin(BigDecimal.valueOf(10.0));
        testProduct = productRepository.save(testProduct);

        productCacheSingletonService.forceRefresh();
    }

    private OrderRecord saveOrder(OrderStatus status, LocalDate deliveryDate, BigDecimal quantity, BigDecimal price) {
        OrderRecord order = new OrderRecord();
        order.setClient(testClient);
        order.setOrderDate(LocalDate.now());
        order.setDeliveryDate(deliveryDate);
        order.setStatus(status);

        OrderItem item = new OrderItem();
        item.setOrderRecord(order);
        item.setProduct(testProduct);
        item.setQuantity(quantity);
        item.setPrice(price);
        order.setOrderItemList(new ArrayList<>(List.of(item)));

        order = orderRecordRepository.save(order);
        productCacheSingletonService.forceRefresh();
        return order;
    }

    @Test
    void getAll_ShouldReturnOrderList() throws Exception {
        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", is(instanceOf(java.util.List.class))))
                .andExpect(jsonPath("$", not(empty())));
    }

    @Test
    void getById_ShouldReturnOrder_WhenExists() throws Exception {
        OrderRecord order = saveOrder(OrderStatus.OPEN, LocalDate.now().plusDays(5), BigDecimal.valueOf(2.0), BigDecimal.valueOf(15.0));

        mockMvc.perform(get("/api/orders/" + order.getId()))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(order.getId().intValue())))
                .andExpect(jsonPath("$.clientId", is(testClient.getId().intValue())))
                .andExpect(jsonPath("$.status", is("OPEN")));
    }

    @Test
    void getById_ShouldReturnNotFound_WhenNotExists() throws Exception {
        mockMvc.perform(get("/api/orders/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getConfirmedOrdersByDate_ShouldReturnGroupedOrders() throws Exception {
        LocalDate targetDate = LocalDate.of(2099, 6, 15);
        saveOrder(OrderStatus.CONFIRMED, targetDate, BigDecimal.valueOf(2.0), BigDecimal.valueOf(15.0));

        mockMvc.perform(get("/api/orders/confirmed-orders-by-date")
                        .param("dateFrom", targetDate.minusDays(1).toString())
                        .param("dateTo", targetDate.plusDays(1).toString()))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$['" + targetDate + "']", hasSize(1)));
    }

    @Test
    void create_ShouldCreateOrderAndReturnLocation_WhenValid() throws Exception {
        UpsertOrderItemRequest itemRequest = new UpsertOrderItemRequest(
                null, BigDecimal.valueOf(5.0), BigDecimal.valueOf(15.0), testProduct.getId());
        UpsertOrderRecordRequest orderRequest = new UpsertOrderRecordRequest(
                LocalDate.now().plusDays(7), testClient.getId(), List.of(itemRequest));

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(orderRequest)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", startsWith("/api/orders/")));
    }

    @Test
    void create_ShouldReturnBadRequest_WhenInvalidRequest() throws Exception {
        UpsertOrderRecordRequest invalidRequest = new UpsertOrderRecordRequest(
                LocalDate.now().plusDays(7), testClient.getId(), Collections.emptyList());

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Invalid order record request"));
    }

    @Test
    void create_ShouldReturnConflict_WhenInsufficientInventory() throws Exception {
        UpsertOrderItemRequest itemRequest = new UpsertOrderItemRequest(
                null, BigDecimal.valueOf(500.0), BigDecimal.valueOf(15.0), testProduct.getId());
        UpsertOrderRecordRequest orderRequest = new UpsertOrderRecordRequest(
                LocalDate.now().plusDays(7), testClient.getId(), List.of(itemRequest));

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(orderRequest)))
                .andExpect(status().isConflict())
                .andExpect(content().string("Not enough inventory."));
    }

    @Test
    void update_ShouldUpdateOrder_WhenValid() throws Exception {
        OrderRecord order = saveOrder(OrderStatus.OPEN, LocalDate.now().plusDays(5), BigDecimal.valueOf(2.0), BigDecimal.valueOf(15.0));
        Long itemId = order.getOrderItemList().getFirst().getId();

        UpsertOrderItemRequest updatedItem = new UpsertOrderItemRequest(
                itemId, BigDecimal.valueOf(4.0), BigDecimal.valueOf(20.0), testProduct.getId());
        UpsertOrderRecordRequest updateRequest = new UpsertOrderRecordRequest(
                LocalDate.now().plusDays(10), testClient.getId(), List.of(updatedItem));

        mockMvc.perform(put("/api/orders/" + order.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk());

        OrderRecord updated = orderRecordRepository.findById(order.getId()).orElseThrow();
        assertEquals(0, BigDecimal.valueOf(4.0).compareTo(updated.getOrderItemList().getFirst().getQuantity()));
        assertEquals(0, BigDecimal.valueOf(20.0).compareTo(updated.getOrderItemList().getFirst().getPrice()));
    }

    @Test
    void update_ShouldReturnBadRequest_WhenOrderNotFound() throws Exception {
        UpsertOrderItemRequest itemRequest = new UpsertOrderItemRequest(
                -1L, BigDecimal.valueOf(2.0), BigDecimal.valueOf(15.0), testProduct.getId());
        UpsertOrderRecordRequest updateRequest = new UpsertOrderRecordRequest(
                LocalDate.now().plusDays(5), testClient.getId(), List.of(itemRequest));

        mockMvc.perform(put("/api/orders/999999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("OrderRecord not found"));
    }

    @Test
    void update_ShouldReturnConflict_WhenInsufficientInventory() throws Exception {
        OrderRecord order = saveOrder(OrderStatus.OPEN, LocalDate.now().plusDays(5), BigDecimal.valueOf(2.0), BigDecimal.valueOf(15.0));
        Long itemId = order.getOrderItemList().getFirst().getId();

        UpsertOrderItemRequest updatedItem = new UpsertOrderItemRequest(
                itemId, BigDecimal.valueOf(500.0), BigDecimal.valueOf(20.0), testProduct.getId());
        UpsertOrderRecordRequest updateRequest = new UpsertOrderRecordRequest(
                LocalDate.now().plusDays(10), testClient.getId(), List.of(updatedItem));

        mockMvc.perform(put("/api/orders/" + order.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isConflict())
                .andExpect(content().string("Not enough inventory."));
    }

    @Test
    void confirmOrder_ShouldSetStatusConfirmed() throws Exception {
        OrderRecord order = saveOrder(OrderStatus.OPEN, LocalDate.now().plusDays(5), BigDecimal.valueOf(2.0), BigDecimal.valueOf(15.0));

        mockMvc.perform(put("/api/orders/" + order.getId() + "/confirm-order"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("CONFIRMED")));
    }

    @Test
    void cancelOrder_ShouldSetStatusCancelled() throws Exception {
        OrderRecord order = saveOrder(OrderStatus.OPEN, LocalDate.now().plusDays(5), BigDecimal.valueOf(2.0), BigDecimal.valueOf(15.0));

        mockMvc.perform(put("/api/orders/" + order.getId() + "/cancel-order"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("CANCELLED")));
    }

    @Test
    void sendOrder_ShouldSetStatusDelivered_WhenConfirmed() throws Exception {
        OrderRecord order = saveOrder(OrderStatus.CONFIRMED, LocalDate.now().plusDays(5), BigDecimal.valueOf(5.0), BigDecimal.valueOf(15.0));

        mockMvc.perform(put("/api/orders/" + order.getId() + "/send-order"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("DELIVERED")));
    }

    @Test
    void sendOrder_ShouldReturnBadRequest_WhenOrderNotConfirmed() throws Exception {
        OrderRecord order = saveOrder(OrderStatus.OPEN, LocalDate.now().plusDays(5), BigDecimal.valueOf(5.0), BigDecimal.valueOf(15.0));

        mockMvc.perform(put("/api/orders/" + order.getId() + "/send-order"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", is("Order record not yet confirmed.")));
    }

    @Test
    void delete_ShouldReturnNoContent_WhenExists() throws Exception {
        OrderRecord order = saveOrder(OrderStatus.OPEN, LocalDate.now().plusDays(5), BigDecimal.valueOf(2.0), BigDecimal.valueOf(15.0));

        mockMvc.perform(delete("/api/orders/" + order.getId()))
                .andExpect(status().isNoContent());

        assertTrue(orderRecordRepository.findById(order.getId()).isEmpty());
    }

    @Test
    void delete_ShouldReturnNotFound_WhenNotExists() throws Exception {
        mockMvc.perform(delete("/api/orders/999999"))
                .andExpect(status().isNotFound());
    }
}
