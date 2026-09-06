package pl.inz.zamowieniabackend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import pl.inz.zamowieniabackend.repositories.ClientRepository;
import pl.inz.zamowieniabackend.repositories.ProductRepository;
import pl.inz.zamowieniabackend.repositories.UserRepository;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class DataSqlInitializationTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private ProductRepository productRepository;

    @Test
    void testDataLoaded() {
        assertTrue(userRepository.count() >= 1, "Should have at least one user (admin)");
        assertTrue(clientRepository.count() >= 5, "Should have at least 5 clients from data.sql");
        assertTrue(productRepository.count() >= 11, "Should have at least 11 products from data.sql");
        
        assertTrue(userRepository.findByUsername("admin").isPresent(), "Admin user should exist");
    }
}
