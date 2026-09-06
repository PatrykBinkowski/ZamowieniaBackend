package pl.inz.zamowieniabackend.repositories;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import pl.inz.zamowieniabackend.entities.Client;
import pl.inz.zamowieniabackend.summaries.ClientSummary;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ClientRepositoryTests {

    @Autowired
    private ClientRepository clientRepository;

    private Client sample(String name) {
        Client c = new Client();
        c.setCompanyName(name);
        c.setEmail(name.toLowerCase().replace(" ", ".") + "@example.com");
        c.setPhone("555-000-111");
        c.setStreet("Testowa");
        c.setBuildingNumber("1");
        c.setCity("Miasto");
        c.setZipCode("00-001");
        c.setNip("1234567890");
        return c;
    }

    @Test
    void canSaveFindAndDeleteClient() {
        Client saved = clientRepository.save(sample("Test Co"));
        assertNotNull(saved.getId(), "Saved client should have generated ID");

        Client found = clientRepository.findById(saved.getId()).orElseThrow();
        assertEquals("Test Co", found.getCompanyName());

        clientRepository.deleteById(saved.getId());
        assertFalse(clientRepository.findById(saved.getId()).isPresent(), "Client should be deleted");
    }

    @Test
    void findAllProjectedBy_returnsSummaries() {
        // ensure some data
        if (clientRepository.count() == 0) {
            clientRepository.saveAll(List.of(sample("A"), sample("B")));
        }
        List<ClientSummary> summaries = clientRepository.findAllProjectedBy();
        assertNotNull(summaries);
        assertFalse(summaries.isEmpty(), "There should be at least one client summary");

        ClientSummary s = summaries.getFirst();
        // Accessing projection should not throw and should provide basic fields
        assertNotNull(s.getId());
        assertNotNull(s.getCompanyName());
        // Ensure fields exist according to projection interface
        s.getEmail();
        s.getPhone();
        s.getStreet();
        s.getBuildingNumber();
        s.getCity();
        s.getZipCode();
        s.getNip();
    }
}
