package pl.inz.zamowieniabackend.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.inz.zamowieniabackend.dtos.ClientDTO;
import pl.inz.zamowieniabackend.entities.Client;
import pl.inz.zamowieniabackend.repositories.ClientRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ClientService {
    private final ClientRepository clientRepository;

    public List<Client> getAll() {
        return clientRepository.findAll();
    }

    public List<ClientDTO> getAllBasic() {
        return clientRepository.findAllProjectedBy();
    }

    public Optional<Client> getById(Long id) {
        return clientRepository.findById(id);
    }

    @Transactional
    public String deleteClient(Long clientId) {
        List<Client> clients = clientRepository.findClientsWithOrderRecords(List.of(clientId));
        if (!clients.isEmpty()) {
            clients.getFirst().setActive(false);
            clientRepository.save(clients.getFirst());
            return "Client " + clientId + " deactivated";
        } else {
            long deleted = clientRepository.removeById(clientId);
            if (deleted == 1) {
                return "Client " + clientId + " deleted";
            } else {
                return "Client " + clientId + " not found";
            }
        }
    }

    @Transactional
    public String deleteClients(List<Long> clientIds) {
        List<Client> clients = new ArrayList<>(clientRepository.findClientsWithOrderRecords(clientIds));
        List<Long> clientIdsToDelete = clientIds.stream()
                .filter(id -> clients.stream().noneMatch(product -> product.getId().equals(id)))
                .toList();
        List<Client> clientsToDelete = new ArrayList<>();
        clientRepository.deleteAllById(clientIdsToDelete);
        for (Client client : clients) {
            if (clientIdsToDelete.contains(client.getId())) {
                clientsToDelete.add(client);
            } else {
                client.setActive(false);
            }
        }
        clients.removeAll(clientsToDelete);
        clientRepository.saveAll(clients);

        return "Deleted " + clientIdsToDelete.size() + " clients and " + (clients.size()) + " clients deactivated";
    }

    @Transactional
    public Client update(long id, Client client) {
        if (clientRepository.existsById(id)) {
            client.setId(id);
            return clientRepository.save(client);
        } else {
            return null;
        }
    }

    @Transactional
    public Client create(Client client) {
        return clientRepository.save(client);
    }
}
