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
import pl.inz.zamowieniabackend.entities.OrderRecord;
import pl.inz.zamowieniabackend.enums.OrderStatus;
import pl.inz.zamowieniabackend.repositories.ClientRepository;
import pl.inz.zamowieniabackend.repositories.OrderRecordRepository;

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
class ClientControllerIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private OrderRecordRepository orderRecordRepository;

    private Client buildClient(String name) {
        Client client = new Client();
        client.setCompanyName(name);
        client.setEmail(name.toLowerCase().replace(" ", ".") + "@example.com");
        client.setPhone("555-000-111");
        client.setStreet("Ulica Testowa");
        client.setBuildingNumber("1A");
        client.setCity("Miasto");
        client.setZipCode("00-001");
        client.setNip("1234567890");
        return client;
    }

    @Test
    void getAll_ShouldReturnClientList() throws Exception {
        mockMvc.perform(get("/api/clients"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", not(empty())))
                .andExpect(jsonPath("$[0].companyName", not(isEmptyOrNullString())));
    }

    @Test
    void getAllBasic_ShouldReturnProjectionList() throws Exception {
        mockMvc.perform(get("/api/clients/basic"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", not(empty())))
                .andExpect(jsonPath("$[0].id", notNullValue()))
                .andExpect(jsonPath("$[0].companyName", not(isEmptyOrNullString())));
    }

    @Test
    void getById_ShouldReturnClient_WhenExists() throws Exception {
        Client saved = clientRepository.save(buildClient("Klient Odczyt"));

        mockMvc.perform(get("/api/clients/" + saved.getId()))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(saved.getId().intValue())))
                .andExpect(jsonPath("$.companyName", is("Klient Odczyt")));
    }

    @Test
    void getById_ShouldReturnNotFound_WhenNotExists() throws Exception {
        mockMvc.perform(get("/api/clients/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void create_ShouldCreateClientAndReturnLocation() throws Exception {
        Client payload = buildClient("Nowy Klient");

        mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", startsWith("/api/clients/")))
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.companyName", is("Nowy Klient")));
    }

    @Test
    void update_ShouldUpdateAndReturnClient_WhenExists() throws Exception {
        Client saved = clientRepository.save(buildClient("Klient Przed Zmiana"));
        Client updatePayload = buildClient("Klient Po Zmianie");
        updatePayload.setCity("Nowe Miasto");

        mockMvc.perform(put("/api/clients/" + saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatePayload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.companyName", is("Klient Po Zmianie")))
                .andExpect(jsonPath("$.city", is("Nowe Miasto")));
    }

    @Test
    void update_ShouldReturnNotFound_WhenNotExists() throws Exception {
        Client updatePayload = buildClient("Nieistniejacy Klient");

        mockMvc.perform(put("/api/clients/999999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatePayload)))
                .andExpect(status().isNotFound());
    }

    @Test
    void delete_ShouldDeleteClient_WhenNoOrders() throws Exception {
        Client saved = clientRepository.save(buildClient("Klient Do Usuniecia"));

        mockMvc.perform(delete("/api/clients/" + saved.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string("Client " + saved.getId() + " deleted"));

        assertTrue(clientRepository.findById(saved.getId()).isEmpty());
    }

    @Test
    void delete_ShouldDeactivateClient_WhenHasOrders() throws Exception {
        Client saved = clientRepository.save(buildClient("Klient Z Zamowieniem"));

        OrderRecord order = new OrderRecord();
        order.setClient(saved);
        order.setOrderDate(LocalDate.now());
        order.setDeliveryDate(LocalDate.now().plusDays(2));
        order.setStatus(OrderStatus.OPEN);
        orderRecordRepository.save(order);

        mockMvc.perform(delete("/api/clients/" + saved.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string("Client " + saved.getId() + " deactivated"));

        assertTrue(clientRepository.findById(saved.getId()).isEmpty());
    }

    @Test
    void delete_ShouldReturnNotFoundMessage_WhenNotExists() throws Exception {
        mockMvc.perform(delete("/api/clients/999999"))
                .andExpect(status().isOk())
                .andExpect(content().string("Client 999999 not found"));
    }

    @Test
    void bulkDelete_ShouldDeleteAndDeactivateClients() throws Exception {
        Client deletable = clientRepository.save(buildClient("Klient Bulk Delete"));
        Client withOrder = clientRepository.save(buildClient("Klient Bulk Deactivate"));

        OrderRecord order = new OrderRecord();
        order.setClient(withOrder);
        order.setOrderDate(LocalDate.now());
        order.setDeliveryDate(LocalDate.now().plusDays(2));
        order.setStatus(OrderStatus.OPEN);
        orderRecordRepository.save(order);

        List<Long> ids = List.of(deletable.getId(), withOrder.getId());

        mockMvc.perform(delete("/api/clients/bulk-delete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ids)))
                .andExpect(status().isOk())
                .andExpect(content().string("Deleted 1 clients and 1 clients deactivated"));

        assertTrue(clientRepository.findById(deletable.getId()).isEmpty());
        assertTrue(clientRepository.findById(withOrder.getId()).isEmpty());
    }
}
