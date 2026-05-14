package pl.inz.zamowieniabackend.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import pl.inz.zamowieniabackend.entities.*;
import pl.inz.zamowieniabackend.enums.OrderStatus;
import pl.inz.zamowieniabackend.repositories.*;

import java.sql.Date;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Configuration
public class DataInitializer {
    @Bean
    public CommandLineRunner initData(
            ClientRepository clientRepository,
            ProductRepository productRepository,
            OrderRecordRepository orderRecordRepository,
            OrderItemRepository orderItemRepository,
            PasswordEncoder passwordEncoder,
            UserRepository userRepository) {
        return args -> {
            User user = new User();
            user.setUsername("admin");
            user.setPassword(passwordEncoder.encode("admin123"));
            user.setRole(User.Role.ROLE_ADMIN);
            user.setTemporaryPassword(false);

            userRepository.save(user);

            Client client1 = new Client();
            client1.setCompanyName("Hurtownia Warzywa-Owoce Kowalski");
            client1.setEmail("zamowienia@kowalski-owoce.pl");
            client1.setPhone("601-234-567");
            client1.setStreet("Targowa");
            client1.setBuildingNumber("12");
            client1.setCity("Warszawa");
            client1.setZipCode("03-734");
            client1.setNip("5213456789");

            Client client2 = new Client();
            client2.setCompanyName("Restauracja Smak i Zdrowie");
            client2.setEmail("kontakt@smak-zdrowie.pl");
            client2.setPhone("602-345-678");
            client2.setStreet("Kucharska");
            client2.setBuildingNumber("5");
            client2.setCity("Kraków");
            client2.setZipCode("30-062");
            client2.setNip("9456783210");

            Client client3 = new Client();
            client3.setCompanyName("Sklep Warzywniak U Ani");
            client3.setEmail("warzywniak@u-ani.pl");
            client3.setPhone("603-456-789");
            client3.setStreet("Warzywna");
            client3.setBuildingNumber("7");
            client3.setCity("Wrocław");
            client3.setZipCode("50-001");
            client3.setNip("8976543210");

            Client client4 = new Client();
            client4.setCompanyName("Market Fresh Sp. z o.o.");
            client4.setEmail("biuro@marketfresh.pl");
            client4.setPhone("604-567-890");
            client4.setStreet("Morska");
            client4.setBuildingNumber("12A");
            client4.setCity("Gdańsk");
            client4.setZipCode("80-001");
            client4.setNip("5841234567");

            Client client5 = new Client();
            client5.setCompanyName("Catering Zielony Talerz");
            client5.setEmail("oferty@zielonytalerz.pl");
            client5.setPhone("605-678-901");
            client5.setStreet("Cateringowa");
            client5.setBuildingNumber("42");
            client5.setCity("Poznań");
            client5.setZipCode("60-001");
            client5.setNip("7784561230");

            List<Client> clients = Arrays.asList(client1, client2, client3, client4, client5);
            clientRepository.saveAll(clients);
            System.out.println(clients);

            List<Client> clientList = clientRepository.findAll();

            Product product1 = new Product();
            product1.setName("Jabłka");
            product1.setDescription("Świeże jabłka, odmiana Gala");
            product1.setPurchasePrice(3.49);
            product1.setUnit("kg");
            product1.setCategory("Owoce");
            product1.setInventoryQuantity(100d);
            product1.setMargin(10d);

            Product product2 = new Product();
            product2.setName("Ziemniaki");
            product2.setDescription("Młode ziemniaki myte");
            product2.setPurchasePrice(2.29);
            product2.setUnit("kg");
            product2.setCategory("Warzywa");
            product2.setInventoryQuantity(200d);
            product2.setMargin(10d);

            Product product3 = new Product();
            product3.setName("Marchew");
            product3.setDescription("Marchew jadalna klasy I");
            product3.setPurchasePrice(2.99);
            product3.setUnit("kg");
            product3.setCategory("Warzywa");
            product3.setInventoryQuantity(150d);
            product3.setMargin(10d);

            Product product4 = new Product();
            product4.setName("Pomidory");
            product4.setDescription("Pomidory malinowe");
            product4.setPurchasePrice(7.49);
            product4.setUnit("kg");
            product4.setCategory("Warzywa");
            product4.setInventoryQuantity(80d);
            product4.setMargin(10d);

            Product product5 = new Product();
            product5.setName("Ogórki");
            product5.setDescription("Ogórki gruntowe");
            product5.setPurchasePrice(5.99);
            product5.setUnit("kg");
            product5.setCategory("Warzywa");
            product5.setInventoryQuantity(120d);
            product5.setMargin(10d);

            Product product6 = new Product();
            product6.setName("Cebula");
            product6.setDescription("Cebula żółta");
            product6.setPurchasePrice(2.49);
            product6.setUnit("kg");
            product6.setCategory("Warzywa");
            product6.setInventoryQuantity(300d);
            product6.setMargin(10d);

            Product product7 = new Product();
            product7.setName("Sałata");
            product7.setDescription("Sałata lodowa");
            product7.setPurchasePrice(4.50);
            product7.setUnit("szt");
            product7.setCategory("Warzywa");
            product7.setInventoryQuantity(60d);
            product7.setMargin(10d);

            Product product8 = new Product();
            product8.setName("Banany");
            product8.setDescription("Banany dojrzewalnia");
            product8.setPurchasePrice(6.49);
            product8.setUnit("kg");
            product8.setCategory("Owoce");
            product8.setInventoryQuantity(90d);
            product8.setMargin(10d);

            Product product9 = new Product();
            product9.setName("Truskawki");
            product9.setDescription("Truskawki świeże");
            product9.setPurchasePrice(12.99);
            product9.setUnit("kg");
            product9.setCategory("Owoce");
            product9.setInventoryQuantity(50d);
            product9.setMargin(10d);

            Product product10 = new Product();
            product10.setName("Papryka");
            product10.setDescription("Papryka czerwona");
            product10.setPurchasePrice(9.99);
            product10.setUnit("kg");
            product10.setCategory("Warzywa");
            product10.setInventoryQuantity(70d);
            product10.setMargin(10d);

            List<Product> products = Arrays.asList(product1, product2, product3, product4, product5, product6, product7, product8, product9, product10);
            productRepository.saveAll(products);

            OrderRecord order1 = new OrderRecord();
            order1.setClient(clientList.get(0));
            order1.setOrderDate(Date.valueOf(LocalDate.now().minusDays(5)));
            order1.setDeliveryDate(Date.valueOf(LocalDate.now().minusDays(3)));
            order1.setStatus(OrderStatus.CONFIRMED);
            orderRecordRepository.save(order1);

            OrderItem orderItem1 = new OrderItem();
            orderItem1.setOrderRecord(order1);
            orderItem1.setProduct(product1);
            orderItem1.setQuantity(2D);
            orderItem1.setPrice(product1.getPurchasePrice() + product1.getPurchasePrice() * (product1.getMargin() * 0.01));

            OrderItem orderItem2 = new OrderItem();
            orderItem2.setOrderRecord(order1);
            orderItem2.setProduct(product2);
            orderItem2.setQuantity(5D);
            orderItem2.setPrice(product2.getPurchasePrice() + product2.getPurchasePrice() * (product2.getMargin() * 0.01));

            OrderRecord order2 = new OrderRecord();
            order2.setClient(client2);
            order2.setOrderDate(Date.valueOf(LocalDate.now().minusDays(2)));
            order2.setDeliveryDate(Date.valueOf(LocalDate.now().minusDays(1)));
            order2.setStatus(OrderStatus.CONFIRMED);
            orderRecordRepository.save(order2);

            OrderItem orderItem3 = new OrderItem();
            orderItem3.setOrderRecord(order2);
            orderItem3.setProduct(product3);
            orderItem3.setQuantity(1D);
            orderItem3.setPrice(product3.getPurchasePrice() + product3.getPurchasePrice() * (product3.getMargin() * 0.01));

            OrderItem orderItem4 = new OrderItem();
            orderItem4.setOrderRecord(order2);
            orderItem4.setProduct(product4);
            orderItem4.setQuantity(10D);
            orderItem4.setPrice(product4.getPurchasePrice() + product4.getPurchasePrice() * (product4.getMargin() * 0.01));

            OrderRecord order3 = new OrderRecord();
            order3.setClient(client3);
            order3.setOrderDate(Date.valueOf(LocalDate.now()));
            order3.setDeliveryDate(Date.valueOf(LocalDate.now().plusDays(2)));
            order3.setStatus(OrderStatus.OPEN);
            orderRecordRepository.save(order3);

            OrderItem orderItem5 = new OrderItem();
            orderItem5.setOrderRecord(order3);
            orderItem5.setProduct(product5);
            orderItem5.setQuantity(3D);
            orderItem5.setPrice(product5.getPurchasePrice() + product5.getPurchasePrice() * (product5.getMargin() * 0.01));

            OrderItem orderItem6 = new OrderItem();
            orderItem6.setOrderRecord(order3);
            orderItem6.setProduct(product2);
            orderItem6.setQuantity(3D);
            orderItem6.setPrice(product2.getPurchasePrice() + product2.getPurchasePrice() * (product2.getMargin() * 0.01));

            OrderRecord order4 = new OrderRecord();
            order4.setClient(clientList.get(0));
            order4.setOrderDate(Date.valueOf(LocalDate.now().minusDays(10)));
            order4.setDeliveryDate(Date.valueOf(LocalDate.now().minusDays(7)));
            order4.setStatus(OrderStatus.DELIVERED);
            orderRecordRepository.save(order4);

            OrderItem orderItem7 = new OrderItem();
            orderItem7.setOrderRecord(order4);
            orderItem7.setProduct(product6);
            orderItem7.setQuantity(2D);
            orderItem7.setPrice(product6.getPurchasePrice() + product6.getPurchasePrice() * (product6.getMargin() * 0.01));

            OrderItem orderItem8 = new OrderItem();
            orderItem8.setOrderRecord(order4);
            orderItem8.setProduct(product7);
            orderItem8.setQuantity(4D);
            orderItem8.setPrice(product7.getPurchasePrice() + product7.getPurchasePrice() * (product7.getMargin() * 0.01));

            OrderRecord order5 = new OrderRecord();
            order5.setClient(client4);
            order5.setOrderDate(Date.valueOf(LocalDate.now().minusDays(1)));
            order5.setDeliveryDate(Date.valueOf(LocalDate.now().plusDays(1)));
            order5.setStatus(OrderStatus.OPEN);
            orderRecordRepository.save(order5);

            OrderItem orderItem9 = new OrderItem();
            orderItem9.setOrderRecord(order5);
            orderItem9.setProduct(product1);
            orderItem9.setQuantity(1D);
            orderItem9.setPrice(product1.getPurchasePrice() + product1.getPurchasePrice() * (product1.getMargin() * 0.01));

            OrderItem orderItem10 = new OrderItem();
            orderItem10.setOrderRecord(order5);
            orderItem10.setProduct(product8);
            orderItem10.setQuantity(2D);
            orderItem10.setPrice(product8.getPurchasePrice() + product8.getPurchasePrice() * (product8.getMargin() * 0.01));

            OrderItem orderItem11 = new OrderItem();
            orderItem11.setOrderRecord(order5);
            orderItem11.setProduct(product9);
            orderItem11.setQuantity(5D);
            orderItem11.setPrice(product9.getPurchasePrice() + product9.getPurchasePrice() * (product9.getMargin() * 0.01));

            OrderRecord order6 = new OrderRecord();
            order6.setClient(client5);
            order6.setOrderDate(Date.valueOf(LocalDate.now().minusDays(15)));
            order6.setDeliveryDate(Date.valueOf(LocalDate.now().plusDays(1)));
            order6.setStatus(OrderStatus.OPEN);
            orderRecordRepository.save(order6);

            OrderItem orderItem12 = new OrderItem();
            orderItem12.setOrderRecord(order6);
            orderItem12.setProduct(product5);
            orderItem12.setQuantity(1D);
            orderItem12.setPrice(product5.getPurchasePrice() + product5.getPurchasePrice() * (product5.getMargin() * 0.01));

            OrderItem orderItem13 = new OrderItem();
            orderItem13.setOrderRecord(order6);
            orderItem13.setProduct(product2);
            orderItem13.setQuantity(6D);
            orderItem13.setPrice(product2.getPurchasePrice() + product2.getPurchasePrice() * (product2.getMargin() * 0.01));

            OrderItem orderItem14 = new OrderItem();
            orderItem14.setOrderRecord(order6);
            orderItem14.setProduct(product4);
            orderItem14.setQuantity(20D);
            orderItem14.setPrice(product4.getPurchasePrice() + product4.getPurchasePrice() * (product4.getMargin() * 0.01));

            OrderItem orderItem15 = new OrderItem();
            orderItem15.setOrderRecord(order6);
            orderItem15.setProduct(product10);
            orderItem15.setQuantity(3D);
            orderItem15.setPrice(product10.getPurchasePrice() + product10.getPurchasePrice() * (product10.getMargin() * 0.01));

            List<OrderItem> orderItems = Arrays.asList(
                    orderItem1, orderItem2, orderItem3,
                    orderItem4, orderItem5, orderItem6,
                    orderItem7, orderItem8, orderItem9,
                    orderItem10, orderItem11, orderItem12,
                    orderItem13, orderItem14, orderItem15
            );
            orderItemRepository.saveAll(orderItems);

            System.out.println("Sample data has been initialized!");

            List<Client> clientList2 = clientRepository.findAll();
            System.out.println(clientList2);
        };
    }
}