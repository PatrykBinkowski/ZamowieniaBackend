package pl.inz.zamowieniabackend.controllers;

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

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "testuser", roles = {"ADMIN"})
class ReportControllerIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRecordRepository orderRecordRepository;

    @Test
    void getSummary_ReturnsOk() throws Exception {
        mockMvc.perform(get("/api/reports/summary")
                        .param("dateFrom", LocalDate.now().minusDays(30).toString())
                        .param("dateTo", LocalDate.now().toString()))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    void getSalesByDay_ReturnsOk() throws Exception {
        mockMvc.perform(get("/api/reports/sales-by-day"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    void getProfitByDay_ReturnsOk() throws Exception {
        mockMvc.perform(get("/api/reports/profit-by-day"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    void getProductProfitability_ReturnsOk() throws Exception {
        mockMvc.perform(get("/api/reports/product-profitability"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    void getMostProfitable_ReturnsOk() throws Exception {
        mockMvc.perform(get("/api/reports/most-profitable")
                        .param("limit", "3"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    void getLeastProfitable_ReturnsOk() throws Exception {
        mockMvc.perform(get("/api/reports/least-profitable"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    void getDashboard_ReturnsOk() throws Exception {
        mockMvc.perform(get("/api/reports/dashboard"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    void getSummary_InvalidDateRange_ReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/reports/summary")
                        .param("dateFrom", LocalDate.now().plusDays(1).toString())
                        .param("dateTo", LocalDate.now().toString()))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message", is("Start date cannot be after end date")));
    }

    @Test
    @Transactional
    void reportEndpoints_CountConfirmedAndDeliveredAsSales() throws Exception {
        Client client = new Client();
        client.setCompanyName("Report Test Client");
        client = clientRepository.save(client);

        Product product1 = new Product();
        product1.setName("Report Product 1");
        product1.setPurchasePrice(new BigDecimal("10.00"));
        product1.setMargin(new BigDecimal("50.00"));
        product1.setInventoryQuantity(new BigDecimal("100"));
        product1 = productRepository.save(product1);

        Product product2 = new Product();
        product2.setName("Report Product 2");
        product2.setPurchasePrice(new BigDecimal("20.00"));
        product2.setMargin(new BigDecimal("50.00"));
        product2.setInventoryQuantity(new BigDecimal("100"));
        product2 = productRepository.save(product2);

        LocalDate day1 = LocalDate.of(2099, 5, 1);
        LocalDate day2 = LocalDate.of(2099, 5, 2);
        LocalDate day3 = LocalDate.of(2099, 5, 3);

        saveOrder(client, product1, OrderStatus.CONFIRMED, day1, new BigDecimal("2"), new BigDecimal("15.00"));
        saveOrder(client, product2, OrderStatus.DELIVERED, day2, new BigDecimal("3"), new BigDecimal("30.00"));
        saveOrder(client, product1, OrderStatus.OPEN, day2, new BigDecimal("1"), new BigDecimal("15.00"));
        saveOrder(client, product1, OrderStatus.CANCELLED, day3, new BigDecimal("10"), new BigDecimal("15.00"));

        String dateFrom = day1.toString();
        String dateTo = day3.toString();

        mockMvc.perform(get("/api/reports/summary")
                        .param("dateFrom", dateFrom)
                        .param("dateTo", dateTo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalSales", is(120.0)))
                .andExpect(jsonPath("$.totalProfit", is(40.0)))
                .andExpect(jsonPath("$.orderCount", is(2)));

        mockMvc.perform(get("/api/reports/sales-by-day")
                        .param("dateFrom", dateFrom)
                        .param("dateTo", dateTo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].date", is(day1.toString())))
                .andExpect(jsonPath("$[0].confirmedSales", is(30.0)))
                .andExpect(jsonPath("$[0].confirmedOrderCount", is(1)))
                .andExpect(jsonPath("$[0].pendingSales", is(0.0)))
                .andExpect(jsonPath("$[0].pendingOrderCount", is(0)))
                .andExpect(jsonPath("$[1].date", is(day2.toString())))
                .andExpect(jsonPath("$[1].confirmedSales", is(90.0)))
                .andExpect(jsonPath("$[1].confirmedOrderCount", is(1)))
                .andExpect(jsonPath("$[1].pendingSales", is(15.0)))
                .andExpect(jsonPath("$[1].pendingOrderCount", is(1)));

        mockMvc.perform(get("/api/reports/profit-by-day")
                        .param("dateFrom", dateFrom)
                        .param("dateTo", dateTo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].date", is(day1.toString())))
                .andExpect(jsonPath("$[0].profit", is(10.0)))
                .andExpect(jsonPath("$[1].date", is(day2.toString())))
                .andExpect(jsonPath("$[1].profit", is(30.0)));

        mockMvc.perform(get("/api/reports/product-profitability")
                        .param("dateFrom", dateFrom)
                        .param("dateTo", dateTo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mockMvc.perform(get("/api/reports/most-profitable")
                        .param("dateFrom", dateFrom)
                        .param("dateTo", dateTo)
                        .param("limit", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].productName", is("Report Product 2")))
                .andExpect(jsonPath("$[0].profit", is(30.0)));

        mockMvc.perform(get("/api/reports/least-profitable")
                        .param("dateFrom", dateFrom)
                        .param("dateTo", dateTo)
                        .param("limit", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].productName", is("Report Product 1")))
                .andExpect(jsonPath("$[0].profit", is(10.0)));

        mockMvc.perform(get("/api/reports/dashboard")
                        .param("dateFrom", dateFrom)
                        .param("dateTo", dateTo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalSales", is(120.0)))
                .andExpect(jsonPath("$.totalProfit", is(40.0)))
                .andExpect(jsonPath("$.orderCount", is(2)))
                .andExpect(jsonPath("$.pendingSales", is(15.0)))
                .andExpect(jsonPath("$.pendingOrderCount", is(1)))
                .andExpect(jsonPath("$.salesByDay", hasSize(2)))
                .andExpect(jsonPath("$.mostProfitableProducts", hasSize(2)))
                .andExpect(jsonPath("$.mostProfitableProducts[0].productName", is("Report Product 2")));
    }

    private void saveOrder(Client client, Product product, OrderStatus status,
                           LocalDate deliveryDate, BigDecimal quantity, BigDecimal price) {
        OrderRecord order = new OrderRecord();
        order.setClient(client);
        order.setOrderDate(deliveryDate.minusDays(1));
        order.setDeliveryDate(deliveryDate);
        order.setStatus(status);

        OrderItem item = new OrderItem();
        item.setOrderRecord(order);
        item.setProduct(product);
        item.setQuantity(quantity);
        item.setPrice(price);
        order.setOrderItemList(List.of(item));

        orderRecordRepository.save(order);
    }
}
