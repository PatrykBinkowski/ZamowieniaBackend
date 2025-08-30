package pl.inz.zamowieniabackend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import pl.inz.zamowieniabackend.repositories.ProductRepository;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ZamowieniaBackendApplicationTests {

    @Autowired
    ProductRepository productRepository;

    @Test
    void groupedProductsAreSeededAndQueryable() {
        var grouped = productRepository.findAllGroupedByCategory();
        assertNotNull(grouped, "Grouped map should not be null");
        assertFalse(grouped.isEmpty(), "Grouped map should contain at least one category from DataInitializer");
        // Basic sanity: each category should have at least one product
        grouped.forEach((cat, list) -> assertFalse(list.isEmpty(), "Category " + cat + " should have products"));
    }
}
