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
import pl.inz.zamowieniabackend.repositories.ClientRepository;

import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "testuser", roles = {"USER"})
class ClientControllerIntegrationTests {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    ClientRepository clientRepository;

    private Map<String, Object> samplePayload(String name) {
        Map<String, Object> m = new HashMap<>();
        m.put("companyName", name);
        m.put("email", name.toLowerCase().replace(" ", ".") + "@example.com");
        m.put("phone", "555-000-111");
        m.put("street", "Ulica Testowa");
        m.put("buildingNumber", "1A");
        m.put("city", "Miasto");
        m.put("zipCode", "00-001");
        m.put("nip", "1234567890");
        return m;
    }

    @Test
    void getAllBasic_returnsProjectionList() throws Exception {
        mockMvc.perform(get("/api/clients/basic"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", not(empty())))
                .andExpect(jsonPath("$[0].id", notNullValue()))
                .andExpect(jsonPath("$[0].companyName", not(isEmptyOrNullString())));
    }

    @Test
    void createUpdateDeleteFlow() throws Exception {
        // Create
        String json = objectMapper.writeValueAsString(samplePayload("Nowy Klient"));
        String location = mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", startsWith("/api/clients/")))
                .andReturn().getResponse().getHeader("Location");

        String id = location.substring(location.lastIndexOf('/') + 1);

        // Read
        mockMvc.perform(get("/api/clients/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.companyName", is("Nowy Klient")));

        // Update
        Map<String, Object> update = samplePayload("Nowy Klient");
        update.put("city", "Nowe Miasto");
        String updateJson = objectMapper.writeValueAsString(update);
        mockMvc.perform(put("/api/clients/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.city", is("Nowe Miasto")));

        Client client = clientRepository.findById(Long.valueOf(id)).orElseThrow();
        System.out.println(client.toString());

        // Delete
        mockMvc.perform(delete("/api/clients/" + id))
                .andExpect(status().isOk());

        // Verify not found
        mockMvc.perform(get("/api/clients/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    void getById_notFound() throws Exception {
        mockMvc.perform(get("/api/clients/999999"))
                .andExpect(status().isNotFound());
    }
}
