package pl.inz.zamowieniabackend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import pl.inz.zamowieniabackend.repositories.OrderItemRepository;
import pl.inz.zamowieniabackend.repositories.OrderRecordRepository;
import pl.inz.zamowieniabackend.repositories.ProductRepository;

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

    @Test
    void groupedProductsAreSeededAndQueryable() {
        var grouped = productRepository.findAllGroupedByCategory();
        assertNotNull(grouped, "Grouped map should not be null");
        assertFalse(grouped.isEmpty(), "Grouped map should contain at least one category from DataInitializer");
        grouped.forEach((cat, list) -> assertFalse(list.isEmpty(), "Category " + cat + " should have products"));
    }

    @Test
    void test() {

    }
}
