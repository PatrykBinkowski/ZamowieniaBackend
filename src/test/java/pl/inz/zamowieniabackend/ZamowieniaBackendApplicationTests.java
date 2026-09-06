package pl.inz.zamowieniabackend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import pl.inz.zamowieniabackend.entities.Client;
import pl.inz.zamowieniabackend.entities.Product;
import pl.inz.zamowieniabackend.repositories.ClientRepository;
import pl.inz.zamowieniabackend.repositories.OrderItemRepository;
import pl.inz.zamowieniabackend.repositories.OrderRecordRepository;
import pl.inz.zamowieniabackend.repositories.ProductRepository;
import pl.inz.zamowieniabackend.summaries.OrderItemSummary;
import pl.inz.zamowieniabackend.summaries.OrderRecordSummary;
import pl.inz.zamowieniabackend.summaries.ProductSalesSummary;

import java.sql.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@WithMockUser(username = "admin", password = "admin123")
class ZamowieniaBackendApplicationTests {

    @Autowired
    ProductRepository productRepository;

    @Autowired
    OrderRecordRepository orderRecordRepository;

    @Autowired
    OrderItemRepository orderItemRepository;

    @Autowired
    ClientRepository clientRepository;

    @Test
    void groupedProductsAreSeededAndQueryable() {
        var grouped = productRepository.findAllGroupedByCategory();
        assertNotNull(grouped, "Grouped map should not be null");
        assertFalse(grouped.isEmpty(), "Grouped map should contain at least one category from DataInitializer");
        grouped.forEach((cat, list) -> assertFalse(list.isEmpty(), "Category " + cat + " should have products"));
    }

    @Test
    void test() {
        List<Product> clients = productRepository.findProductsWithOrderItems(List.of(9L, 10L, 11L));
        System.out.println(clients);
    }
}
