-- User admin (password: admin123)
INSERT INTO User (username, password, role, temporary_password) VALUES ('admin', '$2b$12$0qsuYOFhLEXEDlNIbeoPnOOmLCgcKhmTLXr3etIwehRTY4h4498Ey', 'ROLE_ADMIN', 0);

-- Clients
INSERT INTO Client (company_name, email, phone, street, building_number, city, zip_code, nip, is_active) VALUES ('Hurtownia Warzywa-Owoce Kowalski', 'zamowienia@kowalski-owoce.pl', '601-234-567', 'Targowa', '12', 'Warszawa', '03-734', '5213456789', 1);
INSERT INTO Client (company_name, email, phone, street, building_number, city, zip_code, nip, is_active) VALUES ('Restauracja Smak i Zdrowie', 'kontakt@smak-zdrowie.pl', '602-345-678', 'Kucharska', '5', 'Kraków', '30-062', '9456783210', 1);
INSERT INTO Client (company_name, email, phone, street, building_number, city, zip_code, nip, is_active) VALUES ('Sklep Warzywniak U Ani', 'warzywniak@u-ani.pl', '603-456-789', 'Warzywna', '7', 'Wrocław', '50-001', '8976543210', 1);
INSERT INTO Client (company_name, email, phone, street, building_number, city, zip_code, nip, is_active) VALUES ('Market Fresh Sp. z o.o.', 'biuro@marketfresh.pl', '604-567-890', 'Morska', '12A', 'Gdańsk', '80-001', '5841234567', 1);
INSERT INTO Client (company_name, email, phone, street, building_number, city, zip_code, nip, is_active) VALUES ('Catering Zielony Talerz', 'oferty@zielonytalerz.pl', '605-678-901', 'Cateringowa', '42', 'Poznań', '60-001', '7784561230', 1);

-- Products
INSERT INTO Product (name, description, purchase_price, unit, category, inventory_quantity, margin, is_active) VALUES ('Jabłka', 'Świeże jabłka, odmiana Gala', 3.49, 'kg', 'Owoce', 100.0, 10.0, 1);
INSERT INTO Product (name, description, purchase_price, unit, category, inventory_quantity, margin, is_active) VALUES ('Ziemniaki', 'Młode ziemniaki myte', 2.29, 'kg', 'Warzywa', 200.0, 10.0, 1);
INSERT INTO Product (name, description, purchase_price, unit, category, inventory_quantity, margin, is_active) VALUES ('Marchew', 'Marchew jadalna klasy I', 2.99, 'kg', 'Warzywa', 150.0, 10.0, 1);
INSERT INTO Product (name, description, purchase_price, unit, category, inventory_quantity, margin, is_active) VALUES ('Pomidory', 'Pomidory malinowe', 7.49, 'kg', 'Warzywa', 80.0, 10.0, 1);
INSERT INTO Product (name, description, purchase_price, unit, category, inventory_quantity, margin, is_active) VALUES ('Ogórki', 'Ogórki gruntowe', 5.99, 'kg', 'Warzywa', 120.0, 10.0, 1);
INSERT INTO Product (name, description, purchase_price, unit, category, inventory_quantity, margin, is_active) VALUES ('Cebula', 'Cebula żółta', 2.49, 'kg', 'Warzywa', 300.0, 10.0, 1);
INSERT INTO Product (name, description, purchase_price, unit, category, inventory_quantity, margin, is_active) VALUES ('Sałata', 'Sałata lodowa', 4.50, 'szt', 'Warzywa', 60.0, 10.0, 1);
INSERT INTO Product (name, description, purchase_price, unit, category, inventory_quantity, margin, is_active) VALUES ('Banany', 'Banany dojrzewalnia', 6.49, 'kg', 'Owoce', 90.0, 10.0, 1);
INSERT INTO Product (name, description, purchase_price, unit, category, inventory_quantity, margin, is_active) VALUES ('Truskawki', 'Truskawki świeże', 12.99, 'kg', 'Owoce', 50.0, 10.0, 1);
INSERT INTO Product (name, description, purchase_price, unit, category, inventory_quantity, margin, is_active) VALUES ('Papryka', 'Papryka czerwona', 9.99, 'kg', 'Warzywa', 70.0, 10.0, 0);
INSERT INTO Product (name, description, purchase_price, unit, category, inventory_quantity, margin, is_active) VALUES ('Papryka zielona', 'Papryka zielona', 9.99, 'kg', 'Warzywa', 70.0, 10.0, 1);

-- OrderRecords
-- order1: client1, 5 days ago, status CONFIRMED
INSERT INTO Order_Record (client_id, order_date, delivery_date, status) VALUES (1, date('now', '-5 days'), date('now', '-3 days'), 1);
-- order2: client2, 2 days ago, status CONFIRMED
INSERT INTO Order_Record (client_id, order_date, delivery_date, status) VALUES (2, date('now', '-2 days'), date('now', '-1 day'), 1);
-- order3: client3, today, status OPEN
INSERT INTO Order_Record (client_id, order_date, delivery_date, status) VALUES (3, date('now'), date('now', '+2 days'), 0);
-- order4: client1, 10 days ago, status DELIVERED
INSERT INTO Order_Record (client_id, order_date, delivery_date, status) VALUES (1, date('now', '-10 days'), date('now', '-7 days'), 2);
-- order5: client5, 1 day ago, status OPEN
INSERT INTO Order_Record (client_id, order_date, delivery_date, status) VALUES (5, date('now', '-1 day'), date('now', '+1 day'), 0);
-- order6: client5, 15 days ago, status OPEN
INSERT INTO Order_Record (client_id, order_date, delivery_date, status) VALUES (5, date('now', '-15 days'), date('now', '+1 day'), 0);

-- OrderItems
-- order1 items: product1 (2kg), product2 (5kg)
INSERT INTO Order_Item (order_record_id, product_id, quantity, price) VALUES (1, 1, 2.0, 3.49 + 3.49 * 0.1);
INSERT INTO Order_Item (order_record_id, product_id, quantity, price) VALUES (1, 2, 5.0, 2.29 + 2.29 * 0.1);
-- order2 items: product3 (1kg), product4 (10kg)
INSERT INTO Order_Item (order_record_id, product_id, quantity, price) VALUES (2, 3, 1.0, 2.99 + 2.99 * 0.1);
INSERT INTO Order_Item (order_record_id, product_id, quantity, price) VALUES (2, 4, 10.0, 7.49 + 7.49 * 0.1);
-- order3 items: product5 (3kg), product2 (3kg)
INSERT INTO Order_Item (order_record_id, product_id, quantity, price) VALUES (3, 5, 3.0, 5.99 + 5.99 * 0.1);
INSERT INTO Order_Item (order_record_id, product_id, quantity, price) VALUES (3, 2, 3.0, 2.29 + 2.29 * 0.1);
-- order4 items: product6 (2kg), product7 (4pcs)
INSERT INTO Order_Item (order_record_id, product_id, quantity, price) VALUES (4, 6, 2.0, 2.49 + 2.49 * 0.1);
INSERT INTO Order_Item (order_record_id, product_id, quantity, price) VALUES (4, 7, 4.0, 4.50 + 4.50 * 0.1);
-- order5 items: product1 (1kg), product8 (2kg), product9 (5kg)
INSERT INTO Order_Item (order_record_id, product_id, quantity, price) VALUES (5, 1, 1.0, 3.49 + 3.49 * 0.1);
INSERT INTO Order_Item (order_record_id, product_id, quantity, price) VALUES (5, 8, 2.0, 6.49 + 6.49 * 0.1);
INSERT INTO Order_Item (order_record_id, product_id, quantity, price) VALUES (5, 9, 5.0, 12.99 + 12.99 * 0.1);
-- order6 items: product5 (1kg), product2 (6kg), product4 (20kg), product10 (3kg)
INSERT INTO Order_Item (order_record_id, product_id, quantity, price) VALUES (6, 5, 1.0, 5.99 + 5.99 * 0.1);
INSERT INTO Order_Item (order_record_id, product_id, quantity, price) VALUES (6, 2, 6.0, 2.29 + 2.29 * 0.1);
INSERT INTO Order_Item (order_record_id, product_id, quantity, price) VALUES (6, 4, 20.0, 7.49 + 7.49 * 0.1);
INSERT INTO Order_Item (order_record_id, product_id, quantity, price) VALUES (6, 10, 3.0, 9.99 + 9.99 * 0.1);
