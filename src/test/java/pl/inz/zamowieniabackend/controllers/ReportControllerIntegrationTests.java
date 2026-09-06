package pl.inz.zamowieniabackend.controllers;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "testuser", roles = {"ADMIN"})
class ReportControllerIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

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
    void getSummary_InvalidDateRange_ThrowsException() throws Exception {
        // ReportServiceImpl throws IllegalArgumentException for invalid date range
        // In MockMvc, unhandled exceptions from the controller are rethrown as ServletException
        org.junit.jupiter.api.Assertions.assertThrows(jakarta.servlet.ServletException.class, () -> {
            mockMvc.perform(get("/api/reports/summary")
                    .param("dateFrom", LocalDate.now().plusDays(1).toString())
                    .param("dateTo", LocalDate.now().toString()));
        });
    }
}
