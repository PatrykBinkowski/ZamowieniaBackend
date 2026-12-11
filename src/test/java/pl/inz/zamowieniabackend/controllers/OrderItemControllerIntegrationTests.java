package pl.inz.zamowieniabackend.controllers;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import pl.inz.zamowieniabackend.entities.OrderItem;
import pl.inz.zamowieniabackend.entities.Product;
import pl.inz.zamowieniabackend.repositories.OrderItemRepository;
import pl.inz.zamowieniabackend.repositories.ProductRepository;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@WithMockUser(username = "admin", roles = {"ADMIN"})
class OrderItemControllerIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private ProductRepository productRepository;

    @Test
    void getAll_ShouldReturnOrderItemList() throws Exception {
        mockMvc.perform(get("/api/order-products"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", is(instanceOf(java.util.List.class))))
                .andExpect(jsonPath("$", not(empty())));
    }

    @Test
    void getById_ShouldReturnOrderItem_WhenExists() throws Exception {
        Product product = new Product();
        product.setName("OrderItem Test Product");
        product.setPurchasePrice(new BigDecimal("10.00"));
        product.setMargin(new BigDecimal("20.00"));
        product.setInventoryQuantity(new BigDecimal("50.00"));
        product = productRepository.save(product);

        OrderItem item = new OrderItem();
        item.setProduct(product);
        item.setQuantity(new BigDecimal("3.00"));
        item.setPrice(new BigDecimal("12.00"));
        item = orderItemRepository.save(item);

        mockMvc.perform(get("/api/order-products/" + item.getId()))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(item.getId().intValue())))
                .andExpect(jsonPath("$.quantity", is(3.0)))
                .andExpect(jsonPath("$.price", is(12.0)));
    }

    @Test
    void getById_ShouldReturnNotFound_WhenNotExists() throws Exception {
        mockMvc.perform(get("/api/order-products/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void delete_ShouldRemoveOrderItem_WhenExists() throws Exception {
        OrderItem item = new OrderItem();
        item.setQuantity(new BigDecimal("2.00"));
        item.setPrice(new BigDecimal("15.00"));
        item = orderItemRepository.save(item);

        mockMvc.perform(delete("/api/order-products/" + item.getId()))
                .andExpect(status().isNoContent());

        assertTrue(orderItemRepository.findById(item.getId()).isEmpty());
    }

    @Test
    void delete_ShouldReturnNotFound_WhenNotExists() throws Exception {
        mockMvc.perform(delete("/api/order-products/999999"))
                .andExpect(status().isNotFound());
    }
}
