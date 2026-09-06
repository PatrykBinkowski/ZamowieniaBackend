package pl.inz.zamowieniabackend.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import pl.inz.zamowieniabackend.entities.Client;
import pl.inz.zamowieniabackend.entities.Product;
import pl.inz.zamowieniabackend.repositories.ClientRepository;
import pl.inz.zamowieniabackend.repositories.ProductRepository;
import pl.inz.zamowieniabackend.requests.UpsertOrderItemRequest;
import pl.inz.zamowieniabackend.requests.UpsertOrderRecordRequest;
import pl.inz.zamowieniabackend.services.ProductCacheSingletonService;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "testuser", roles = {"ADMIN"})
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
    private ProductCacheSingletonService productCacheSingletonService;

    @Test
    void getAll_ReturnsList() throws Exception {
        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", is(instanceOf(java.util.List.class))));
    }

    @Test
    void createUpdateDeleteFlow() throws Exception {
        // Prepare Data
        Client client = new Client();
        client.setCompanyName("Order Client");
        client = clientRepository.save(client);

        Product product = new Product();
        product.setName("Order Product");
        product.setInventoryQuantity(100.0);
        product.setPurchasePrice(10.0);
        product.setMargin(10.0);
        product = productRepository.save(product);
        productCacheSingletonService.forceRefresh();

        UpsertOrderItemRequest itemRequest = new UpsertOrderItemRequest(null, 5.0, 15.0, product.getId());
        UpsertOrderRecordRequest orderRequest = new UpsertOrderRecordRequest(Date.valueOf(LocalDate.now().plusDays(7)), client.getId(), List.of(itemRequest));

        // Create
        String json = objectMapper.writeValueAsString(orderRequest);
        String location = mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", startsWith("/api/orders/")))
                .andReturn().getResponse().getHeader("Location");

        String id = location.substring(location.lastIndexOf('/') + 1);

        // Read
        mockMvc.perform(get("/api/orders/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", notNullValue()));

        // Delete
        mockMvc.perform(delete("/api/orders/" + id))
                .andExpect(status().isNoContent());

        // Verify
        mockMvc.perform(get("/api/orders/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    void getById_NotFound() throws Exception {
        mockMvc.perform(get("/api/orders/999999"))
                .andExpect(status().isNotFound());
    }
}
