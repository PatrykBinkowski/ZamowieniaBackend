package pl.inz.zamowieniabackend.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@WithMockUser(username = "admin", roles = {"ADMIN"})
class ProductControllerIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private OrderRecordRepository orderRecordRepository;

    private Product buildProduct(String name) {
        Product product = new Product();
        product.setName(name);
        product.setCategory("Test");
        product.setUnit("kg");
        product.setPurchasePrice(BigDecimal.valueOf(100.0));
        product.setMargin(BigDecimal.valueOf(20.0));
        product.setInventoryQuantity(BigDecimal.valueOf(50.0));
        return product;
    }

    @Test
    void getAllByCategory_ShouldReturnGroupedProducts() throws Exception {
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", is(instanceOf(java.util.Map.class))))
                .andExpect(jsonPath("$", not(anEmptyMap())));
    }

    @Test
    void getAll_ShouldReturnProductList() throws Exception {
        mockMvc.perform(get("/api/products/all"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", is(instanceOf(java.util.List.class))))
                .andExpect(jsonPath("$", not(empty())));
    }

    @Test
    void getById_ShouldReturnProduct_WhenExists() throws Exception {
        Product saved = productRepository.save(buildProduct("Produkt Odczyt"));

        mockMvc.perform(get("/api/products/" + saved.getId()))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(saved.getId().intValue())))
                .andExpect(jsonPath("$.name", is("Produkt Odczyt")));
    }

    @Test
    void getById_ShouldReturnNotFound_WhenNotExists() throws Exception {
        mockMvc.perform(get("/api/products/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void create_ShouldCreateProductAndReturnLocation() throws Exception {
        Product product = buildProduct("Integracja Produkt");

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(product)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", startsWith("/api/products/")))
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.name", is("Integracja Produkt")));
    }

    @Test
    void update_ShouldUpdateAndReturnProduct_WhenExists() throws Exception {
        Product saved = productRepository.save(buildProduct("Produkt Przed Zmiana"));
        Product updatePayload = buildProduct("Zmieniony Produkt");

        mockMvc.perform(put("/api/products/" + saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatePayload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(saved.getId().intValue())))
                .andExpect(jsonPath("$.name", is("Zmieniony Produkt")));
    }

    @Test
    void update_ShouldReturnNotFound_WhenNotExists() throws Exception {
        Product updatePayload = buildProduct("Nieistniejacy Produkt");

        mockMvc.perform(put("/api/products/999999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatePayload)))
                .andExpect(status().isNotFound());
    }

    @Test
    void delete_ShouldDeleteProduct_WhenNoOrderItems() throws Exception {
        Product saved = productRepository.save(buildProduct("Produkt Do Usuniecia"));

        mockMvc.perform(delete("/api/products/" + saved.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string("Product " + saved.getId() + " deleted"));

        assertTrue(productRepository.findById(saved.getId()).isEmpty());
    }

    @Test
    void delete_ShouldDeactivateProduct_WhenHasOrderItems() throws Exception {
        Product saved = productRepository.save(buildProduct("Produkt Z Zamowieniem"));
        createOrderWithProduct(saved, LocalDate.now(), BigDecimal.valueOf(2.0), BigDecimal.valueOf(120.0));

        mockMvc.perform(delete("/api/products/" + saved.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string("Product " + saved.getId() + " deactivated"));

        assertTrue(productRepository.findById(saved.getId()).isEmpty());
    }

    @Test
    void delete_ShouldReturnNotFound_WhenNotExists() throws Exception {
        mockMvc.perform(delete("/api/products/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void bulkDelete_ShouldDeleteAndDeactivateProducts() throws Exception {
        Product deletable = productRepository.save(buildProduct("Produkt Bulk Delete"));
        Product withOrder = productRepository.save(buildProduct("Produkt Bulk Deactivate"));
        createOrderWithProduct(withOrder, LocalDate.now(), BigDecimal.valueOf(3.0), BigDecimal.valueOf(120.0));

        List<Long> ids = List.of(deletable.getId(), withOrder.getId());

        mockMvc.perform(delete("/api/products/bulk-delete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ids)))
                .andExpect(status().isOk())
                .andExpect(content().string("Deleted 1 products and 1 deactivated"));

        assertTrue(productRepository.findById(deletable.getId()).isEmpty());
        assertTrue(productRepository.findById(withOrder.getId()).isEmpty());
    }

    @Test
    void getDailyQuantities_ShouldReturnMap_WhenExists() throws Exception {
        Product saved = productRepository.save(buildProduct("Produkt Statystyki"));
        LocalDate orderDate = LocalDate.now().minusDays(1);
        createOrderWithProduct(saved, orderDate, BigDecimal.valueOf(4.0), BigDecimal.valueOf(125.0));

        mockMvc.perform(get("/api/products/" + saved.getId() + "/daily-quantities"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$['" + orderDate + "'].quantity", is(4)))
                .andExpect(jsonPath("$['" + orderDate + "'].price", is(500)));
    }

    @Test
    void getDailyQuantities_ShouldReturnNotFound_WhenNotExists() throws Exception {
        mockMvc.perform(get("/api/products/999999/daily-quantities"))
                .andExpect(status().isNotFound());
    }

    private void createOrderWithProduct(Product product, LocalDate orderDate, BigDecimal quantity, BigDecimal price) {
        Client client = new Client();
        client.setCompanyName("Product Test Client");
        client = clientRepository.save(client);

        OrderRecord order = new OrderRecord();
        order.setClient(client);
        order.setOrderDate(orderDate);
        order.setDeliveryDate(orderDate.plusDays(2));
        order.setStatus(OrderStatus.OPEN);

        OrderItem item = new OrderItem();
        item.setOrderRecord(order);
        item.setProduct(product);
        item.setQuantity(quantity);
        item.setPrice(price);
        order.setOrderItemList(List.of(item));

        orderRecordRepository.save(order);
    }
}
