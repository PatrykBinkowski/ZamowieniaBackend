package pl.inz.zamowieniabackend.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.inz.zamowieniabackend.entities.Client;
import pl.inz.zamowieniabackend.repositories.ClientRepository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientServiceUnitTest {

    @Mock
    private ClientRepository clientRepository;

    @InjectMocks
    private ClientService clientService;

    private Client client;

    @BeforeEach
    void setUp() {
        client = new Client();
        client.setId(1L);
        client.setCompanyName("Test Client");
        client.setActive(true);
    }

    @Test
    void deleteClient_ShouldDeactivate_WhenHasOrders() {
        when(clientRepository.findClientsWithOrderRecords(List.of(1L))).thenReturn(List.of(client));

        String result = clientService.deleteClient(1L);

        assertEquals("Client 1 deactivated", result);
        assertFalse(client.isActive());
        verify(clientRepository).save(client);
    }

    @Test
    void deleteClient_ShouldDelete_WhenNoOrders() {
        when(clientRepository.findClientsWithOrderRecords(List.of(1L))).thenReturn(Collections.emptyList());
        when(clientRepository.removeById(1L)).thenReturn(1L);

        String result = clientService.deleteClient(1L);

        assertEquals("Client 1 deleted", result);
        verify(clientRepository).removeById(1L);
    }

    @Test
    void deleteClient_ShouldReturnNotFound_WhenNotExists() {
        when(clientRepository.findClientsWithOrderRecords(List.of(1L))).thenReturn(Collections.emptyList());
        when(clientRepository.removeById(1L)).thenReturn(0L);

        String result = clientService.deleteClient(1L);

        assertEquals("Client 1 not found", result);
    }

    @Test
    void deleteClients_ShouldBulkDeleteAndDeactivate() {
        List<Long> ids = Arrays.asList(1L, 2L);
        Client c1 = new Client(); c1.setId(1L); c1.setActive(true);
        // c2 has no orders
        when(clientRepository.findClientsWithOrderRecords(ids)).thenReturn(List.of(c1));

        String result = clientService.deleteClients(ids);

        assertTrue(result.contains("Deleted 1 clients"));
        assertTrue(result.contains("1 clients deactivated"));
        assertFalse(c1.isActive());
        verify(clientRepository).deleteAllById(anyList());
        verify(clientRepository).saveAll(anyList());
    }

    @Test
    void update_ShouldReturnUpdatedClient_WhenExists() {
        Client updateData = new Client();
        updateData.setCompanyName("Updated Name");
        when(clientRepository.existsById(1L)).thenReturn(true);
        when(clientRepository.save(any(Client.class))).thenAnswer(i -> i.getArguments()[0]);

        Client result = clientService.update(1L, updateData);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Updated Name", result.getCompanyName());
    }

    @Test
    void update_ShouldReturnNull_WhenNotExists() {
        when(clientRepository.existsById(1L)).thenReturn(false);

        Client result = clientService.update(1L, new Client());

        assertNull(result);
    }

    @Test
    void create_ShouldSaveClient() {
        when(clientRepository.save(client)).thenReturn(client);

        Client result = clientService.create(client);

        assertEquals(client, result);
        verify(clientRepository).save(client);
    }
}
