package pl.inz.zamowieniabackend.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import pl.inz.zamowieniabackend.entities.Client;
import pl.inz.zamowieniabackend.entities.OrderProduct;
import pl.inz.zamowieniabackend.entities.OrderRecord;
import pl.inz.zamowieniabackend.entities.Product;
import pl.inz.zamowieniabackend.repositories.ClientRepository;
import pl.inz.zamowieniabackend.repositories.OrderProductRepository;
import pl.inz.zamowieniabackend.repositories.OrderRecordRepository;
import pl.inz.zamowieniabackend.repositories.ProductRepository;

import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(
            ClientRepository clientRepository,
            ProductRepository productRepository,
            OrderRecordRepository orderRecordRepository,
            OrderProductRepository orderProductRepository) {
        return args -> {
            // Create clients
            Client client1 = new Client();
            client1.setCompanyName("ABC Company");
            client1.setEmail("contact@abccompany.com");
            client1.setPhone("123-456-7890");
            client1.setStreet("Main Street");
            client1.setStreetNumber("123");
            client1.setCity("Warsaw");
            client1.setZipCode("00-001");
            client1.setNip("1234567890");

            Client client2 = new Client();
            client2.setCompanyName("XYZ Corporation");
            client2.setEmail("info@xyzcorp.com");
            client2.setPhone("987-654-3210");
            client2.setStreet("Business Avenue");
            client2.setStreetNumber("456");
            client2.setCity("Krakow");
            client2.setZipCode("30-001");
            client2.setNip("0987654321");

            Client client3 = new Client();
            client3.setCompanyName("Tech Solutions");
            client3.setEmail("support@techsolutions.com");
            client3.setPhone("555-123-4567");
            client3.setStreet("Innovation Road");
            client3.setStreetNumber("789");
            client3.setCity("Wroclaw");
            client3.setZipCode("50-001");
            client3.setNip("5678901234");

            Client client4 = new Client();
            client4.setCompanyName("Green Foods Sp. z o.o.");
            client4.setEmail("sales@greenfoods.pl");
            client4.setPhone("600-111-222");
            client4.setStreet("Morska");
            client4.setStreetNumber("12A");
            client4.setCity("Gdansk");
            client4.setZipCode("80-001");
            client4.setNip("1122334455");

            Client client5 = new Client();
            client5.setCompanyName("BuildIt Ltd.");
            client5.setEmail("office@buildit.com");
            client5.setPhone("700-222-333");
            client5.setStreet("Industrial Way");
            client5.setStreetNumber("42");
            client5.setCity("Poznan");
            client5.setZipCode("60-001");
            client5.setNip("5566778899");

            // Save clients
            List<Client> clients = Arrays.asList(client1, client2, client3, client4, client5);
            clientRepository.saveAll(clients);

            List<Client> clientList = clientRepository.findAll();

            // Create products
            Product product1 = new Product();
            product1.setName("Laptop");
            product1.setDescription("High-performance laptop with 16GB RAM");
            product1.setPrice(3999.99);
            product1.setUnit("piece");
            product1.setCategory("Electronics");

            Product product2 = new Product();
            product2.setName("Office Chair");
            product2.setDescription("Ergonomic office chair with adjustable height");
            product2.setPrice(599.99);
            product2.setUnit("piece");
            product2.setCategory("Furniture");

            Product product3 = new Product();
            product3.setName("Printer");
            product3.setDescription("Color laser printer with wireless connectivity");
            product3.setPrice(1299.99);
            product3.setUnit("piece");
            product3.setCategory("Office Equipment");

            Product product4 = new Product();
            product4.setName("Paper");
            product4.setDescription("A4 printing paper, 80g/m²");
            product4.setPrice(19.99);
            product4.setUnit("ream");
            product4.setCategory("Office Supplies");

            Product product5 = new Product();
            product5.setName("Desk");
            product5.setDescription("Large office desk with drawers");
            product5.setPrice(899.99);
            product5.setUnit("piece");
            product5.setCategory("Furniture");

            // Save products
            Product product6 = new Product();
            product6.setName("Monitor");
            product6.setDescription("27-inch IPS monitor");
            product6.setPrice(799.99);
            product6.setUnit("piece");
            product6.setCategory("Electronics");

            Product product7 = new Product();
            product7.setName("Keyboard");
            product7.setDescription("Mechanical keyboard with backlight");
            product7.setPrice(249.99);
            product7.setUnit("piece");
            product7.setCategory("Accessories");

            Product product8 = new Product();
            product8.setName("Mouse");
            product8.setDescription("Wireless ergonomic mouse");
            product8.setPrice(149.99);
            product8.setUnit("piece");
            product8.setCategory("Accessories");

            Product product9 = new Product();
            product9.setName("USB-C Cable");
            product9.setDescription("Durable USB-C to USB-C cable, 1m");
            product9.setPrice(39.99);
            product9.setUnit("piece");
            product9.setCategory("Accessories");

            Product product10 = new Product();
            product10.setName("Coffee Beans");
            product10.setDescription("Arabica coffee beans, 1kg bag");
            product10.setPrice(89.99);
            product10.setUnit("bag");
            product10.setCategory("Beverages");

            List<Product> products = Arrays.asList(product1, product2, product3, product4, product5, product6, product7, product8, product9, product10);
            productRepository.saveAll(products);

            // Create orders
            // Order 1 for client 1
            OrderRecord order1 = new OrderRecord();
            order1.setClient(clientList.get(0));
            order1.setDate(Date.valueOf(LocalDate.now().minusDays(5)));
            orderRecordRepository.save(order1);
//
            // Order items for order 1
            OrderProduct orderProduct1 = new OrderProduct();
            orderProduct1.setOrderRecord(order1);
            orderProduct1.setProduct(product1);
            orderProduct1.setAmount(2);
            orderProduct1.setPrice(product1.getPrice());

            OrderProduct orderProduct2 = new OrderProduct();
            orderProduct2.setOrderRecord(order1);
            orderProduct2.setProduct(product2);
            orderProduct2.setAmount(5);
            orderProduct2.setPrice(product2.getPrice());

            // Order 2 for client 2
            OrderRecord order2 = new OrderRecord();
            order2.setClient(client2);
            order2.setDate(Date.valueOf(LocalDate.now().minusDays(2)));
            orderRecordRepository.save(order2);

            // Order items for order 2
            OrderProduct orderProduct3 = new OrderProduct();
            orderProduct3.setOrderRecord(order2);
            orderProduct3.setProduct(product3);
            orderProduct3.setAmount(1);
            orderProduct3.setPrice(product3.getPrice());

            OrderProduct orderProduct4 = new OrderProduct();
            orderProduct4.setOrderRecord(order2);
            orderProduct4.setProduct(product4);
            orderProduct4.setAmount(10);
            orderProduct4.setPrice(product4.getPrice());

            // Order 3 for client 3
            OrderRecord order3 = new OrderRecord();
            order3.setClient(client3);
            order3.setDate(Date.valueOf(LocalDate.now()));
            orderRecordRepository.save(order3);

            // Order items for order 3
            OrderProduct orderProduct5 = new OrderProduct();
            orderProduct5.setOrderRecord(order3);
            orderProduct5.setProduct(product5);
            orderProduct5.setAmount(3);
            orderProduct5.setPrice(product5.getPrice());

            OrderProduct orderProduct6 = new OrderProduct();
            orderProduct6.setOrderRecord(order3);
            orderProduct6.setProduct(product2);
            orderProduct6.setAmount(3);
            orderProduct6.setPrice(product2.getPrice());

            // Order 4 for client 1
            OrderRecord order4 = new OrderRecord();
            order4.setClient(clientList.get(0));
            order4.setDate(Date.valueOf(LocalDate.now().minusDays(10)));
            orderRecordRepository.save(order4);

            OrderProduct orderProduct7 = new OrderProduct();
            orderProduct7.setOrderRecord(order4);
            orderProduct7.setProduct(product6);
            orderProduct7.setAmount(2);
            orderProduct7.setPrice(product6.getPrice());

            OrderProduct orderProduct8 = new OrderProduct();
            orderProduct8.setOrderRecord(order4);
            orderProduct8.setProduct(product7);
            orderProduct8.setAmount(4);
            orderProduct8.setPrice(product7.getPrice());

            // Order 5 for client 4
            OrderRecord order5 = new OrderRecord();
            order5.setClient(client4);
            order5.setDate(Date.valueOf(LocalDate.now().minusDays(1)));
            orderRecordRepository.save(order5);

            OrderProduct orderProduct9 = new OrderProduct();
            orderProduct9.setOrderRecord(order5);
            orderProduct9.setProduct(product1);
            orderProduct9.setAmount(1);
            orderProduct9.setPrice(product1.getPrice());

            OrderProduct orderProduct10 = new OrderProduct();
            orderProduct10.setOrderRecord(order5);
            orderProduct10.setProduct(product8);
            orderProduct10.setAmount(2);
            orderProduct10.setPrice(product8.getPrice());

            OrderProduct orderProduct11 = new OrderProduct();
            orderProduct11.setOrderRecord(order5);
            orderProduct11.setProduct(product9);
            orderProduct11.setAmount(5);
            orderProduct11.setPrice(product9.getPrice());

            // Order 6 for client 5
            OrderRecord order6 = new OrderRecord();
            order6.setClient(client5);
            order6.setDate(Date.valueOf(LocalDate.now().minusDays(15)));
            orderRecordRepository.save(order6);

            OrderProduct orderProduct12 = new OrderProduct();
            orderProduct12.setOrderRecord(order6);
            orderProduct12.setProduct(product5);
            orderProduct12.setAmount(1);
            orderProduct12.setPrice(product5.getPrice());

            OrderProduct orderProduct13 = new OrderProduct();
            orderProduct13.setOrderRecord(order6);
            orderProduct13.setProduct(product2);
            orderProduct13.setAmount(6);
            orderProduct13.setPrice(product2.getPrice());

            OrderProduct orderProduct14 = new OrderProduct();
            orderProduct14.setOrderRecord(order6);
            orderProduct14.setProduct(product4);
            orderProduct14.setAmount(20);
            orderProduct14.setPrice(product4.getPrice());

            OrderProduct orderProduct15 = new OrderProduct();
            orderProduct15.setOrderRecord(order6);
            orderProduct15.setProduct(product10);
            orderProduct15.setAmount(3);
            orderProduct15.setPrice(product10.getPrice());

            // Save order products
            List<OrderProduct> orderProducts = Arrays.asList(
                    orderProduct1, orderProduct2, orderProduct3,
                    orderProduct4, orderProduct5, orderProduct6,
                    orderProduct7, orderProduct8, orderProduct9,
                    orderProduct10, orderProduct11, orderProduct12,
                    orderProduct13, orderProduct14, orderProduct15
            );
            orderProductRepository.saveAll(orderProducts);

            System.out.println("Sample data has been initialized!");

            List<Client> clientList2 = clientRepository.findAll();
            System.out.println(clientList2);
        };
    }
}