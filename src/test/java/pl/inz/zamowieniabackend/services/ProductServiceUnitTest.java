package pl.inz.zamowieniabackend.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.inz.zamowieniabackend.entities.Product;
import pl.inz.zamowieniabackend.repositories.OrderItemRepository;
import pl.inz.zamowieniabackend.repositories.ProductRepository;
import pl.inz.zamowieniabackend.summaries.ProductDailySalesSummary;

import java.sql.Date;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceUnitTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private OrderItemRepository orderItemRepository;

    @InjectMocks
    private ProductService productService;

    private Product product;

    @BeforeEach
    void setUp() {
        product = new Product();
        product.setId(1L);
        product.setName("Test Product");
        product.setCategory("Test Category");
        product.setActive(true);
    }

    @Test
    void getAllByCategory_ShouldReturnGroupedProducts() {
        Map<String, List<Product>> expectedMap = new HashMap<>();
        expectedMap.put("Test Category", List.of(product));
        when(productRepository.findAllGroupedByCategory()).thenReturn(expectedMap);

        Map<String, List<Product>> result = productService.getAllByCategory();

        assertEquals(expectedMap, result);
        verify(productRepository).findAllGroupedByCategory();
    }

    @Test
    void getAll_ShouldReturnAllProducts() {
        List<Product> products = List.of(product);
        when(productRepository.findAll()).thenReturn(products);

        List<Product> result = productService.getAll();

        assertEquals(products, result);
        verify(productRepository).findAll();
    }

    @Test
    void getById_ShouldReturnProduct_WhenExists() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        Optional<Product> result = productService.getById(1L);

        assertTrue(result.isPresent());
        assertEquals(product, result.get());
    }

    @Test
    void create_ShouldSaveProduct() {
        when(productRepository.save(product)).thenReturn(product);

        Product result = productService.create(product);

        assertEquals(product, result);
        verify(productRepository).save(product);
    }

    @Test
    void update_ShouldUpdate_WhenExists() {
        Product updateData = new Product();
        updateData.setName("Updated Name");
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenAnswer(i -> i.getArguments()[0]);

        Optional<Product> result = productService.update(1L, updateData);

        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getId());
        assertEquals("Updated Name", result.get().getName());
    }

    @Test
    void delete_ShouldDelete_WhenNoOrderItems() {
        when(productRepository.existsById(1L)).thenReturn(true);
        when(productRepository.findProductsWithOrderItems(List.of(1L))).thenReturn(Collections.emptyList());

        Optional<String> result = productService.delete(1L);

        assertEquals(Optional.of("Product 1 deleted"), result);
        verify(productRepository).deleteById(1L);
    }

    @Test
    void delete_ShouldDeactivate_WhenHasOrderItems() {
        when(productRepository.existsById(1L)).thenReturn(true);
        when(productRepository.findProductsWithOrderItems(List.of(1L))).thenReturn(List.of(product));

        Optional<String> result = productService.delete(1L);

        assertEquals(Optional.of("Product 1 deactivated"), result);
        assertFalse(product.isActive());
        verify(productRepository).save(product);
    }

    @Test
    void bulkDelete_ShouldWorkCorrectly() {
        List<Long> ids = Arrays.asList(1L, 2L);
        Product p1 = new Product(); p1.setId(1L); p1.setActive(true);
        // p2 doesn't have order items, so it's not in the list returned by findProductsWithOrderItems
        when(productRepository.findProductsWithOrderItems(ids)).thenReturn(List.of(p1));

        String result = productService.bulkDelete(ids);

        assertTrue(result.contains("Deleted 1 products"));
        assertTrue(result.contains("1 deactivated"));
        assertFalse(p1.isActive());
        verify(productRepository).deleteAllById(anyList());
        verify(productRepository).saveAll(anyList());
    }

    @Test
    void getDailyQuantities_ShouldReturnMap_WhenExists() {
        Date date = new Date(System.currentTimeMillis());
        ProductDailySalesSummary summary = new ProductDailySalesSummary(date, 10.0, 100.0);
        Map<Date, ProductDailySalesSummary> expectedMap = Map.of(date, summary);

        when(productRepository.existsById(1L)).thenReturn(true);
        when(orderItemRepository.findDailyQuantityForProductAsMap(1L)).thenReturn(expectedMap);

        Optional<Map<Date, ProductDailySalesSummary>> result = productService.getDailyQuantities(1L);

        assertTrue(result.isPresent());
        assertEquals(expectedMap, result.get());
    }
}
