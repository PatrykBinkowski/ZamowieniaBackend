-- User admin (password: admin123)
INSERT INTO User (id, username, password, role, temporary_password) VALUES (1,'admin', '$2b$12$0qsuYOFhLEXEDlNIbeoPnOOmLCgcKhmTLXr3etIwehRTY4h4498Ey', 'ROLE_ADMIN', 0) ON CONFLICT DO NOTHING;

-- Clients
INSERT INTO Client (id, company_name, email, phone, street, building_number, city, zip_code, nip, is_active) VALUES
(1, 'Hurtownia Warzywa-Owoce Kowalski', 'zamowienia@kowalski-owoce.pl', '601-234-567', 'Targowa', '12', 'Warszawa', '03-734', '5213456789', true),
(2, 'Restauracja Smak i Zdrowie', 'kontakt@smak-zdrowie.pl', '602-345-678', 'Kucharska', '5', 'Kraków', '30-062', '9456783210', true),
(3, 'Sklep Warzywniak U Ani', 'warzywniak@u-ani.pl', '603-456-789', 'Warzywna', '7', 'Wrocław', '50-001', '8976543210', true),
(4, 'Market Fresh Sp. z o.o.', 'biuro@marketfresh.pl', '604-567-890', 'Morska', '12A', 'Gdańsk', '80-001', '5841234567', true),
(5, 'Catering Zielony Talerz', 'oferty@zielonytalerz.pl', '605-678-901', 'Cateringowa', '42', 'Poznań', '60-001', '7784561230', true)
ON CONFLICT DO NOTHING;

-- Products
INSERT INTO Product (id, name, description, purchase_price, unit, category, inventory_quantity, margin, is_active, purchase_date) VALUES
(1,'Jabłka', 'Świeże jabłka, odmiana Gala', 3.49, 'kg', 'Owoce', 100.0, 10.0, true, date('now', '-3 days')),
(2,'Ziemniaki', 'Młode ziemniaki myte', 2.29, 'kg', 'Warzywa', 200.0, 10.0, true, date('now', '-5 days')),
(3,'Marchew', 'Marchew jadalna klasy I', 2.99, 'kg', 'Warzywa', 150.0, 10.0, true, date('now', '-4 days')),
(4,'Pomidory', 'Pomidory malinowe', 7.49, 'kg', 'Warzywa', 80.0, 10.0, true, date('now', '-6 days')),
(5,'Ogórki', 'Ogórki gruntowe', 5.99, 'kg', 'Warzywa', 120.0, 10.0, true, date('now', '-6 days')),
(6,'Cebula', 'Cebula żółta', 2.49, 'kg', 'Warzywa', 300.0, 10.0, true, date('now', '-3 days')),
(7,'Sałata', 'Sałata lodowa', 4.50, 'szt', 'Warzywa', 60.0, 10.0, true, date('now', '-5 days')),
(8,'Banany', 'Banany dojrzewalnia', 6.49, 'kg', 'Owoce', 90.0, 10.0, true, date('now', '-3 days')),
(9,'Truskawki', 'Truskawki świeże', 12.99, 'kg', 'Owoce', 50.0, 10.0, true, date('now', '-4 days')),
(10,'Papryka', 'Papryka czerwona', 9.99, 'kg', 'Warzywa', 70.0, 10.0, true, date('now', '-5 days')),
(11,'Papryka zielona', 'Papryka zielona', 9.99, 'kg', 'Warzywa', 70.0, 10.0, true, date('now', '-5 days'))
ON CONFLICT DO NOTHING;
-- OrderRecords
-- order1: client1, 5 days ago, status CONFIRMED
INSERT INTO Order_Record (id, client_id, order_date, delivery_date, status) VALUES
(1,1, date('now', '-5 days'), date('now', '-3 days'), 'OPEN'),
(2,2, date('now', '-2 days'), date('now', '-1 day'), 'DELIVERED'),
(3,3, date('now'), date('now', '+2 days'), 'CONFIRMED'),
(4,1, date('now', '-10 days'), date('now', '-7 days'), 'DELIVERED'),
(5,5, date('now', '-1 day'), date('now', '+1 day'), 'OPEN'),
(6,5, date('now', '-15 days'), date('now', '+1 day'), 'CONFIRMED')
ON CONFLICT DO NOTHING;

-- OrderItems
-- order1 items: product1 (2kg), product2 (5kg)
INSERT INTO Order_Item (id, order_record_id, product_id, quantity, price) VALUES (1,1, 1, 2.0, 3.49 + 3.49 * 0.1),
(2,1, 2, 5.0, 2.29 + 2.29 * 0.1),
-- order2 items: product3 (1kg), product4 (10kg)
(3,2, 3, 1.0, 2.99 + 2.99 * 0.1),
(4,2, 4, 10.0, 7.49 + 7.49 * 0.1),
-- order3 items: product5 (3kg), product2 (3kg)
(5,3, 5, 3.0, 5.99 + 5.99 * 0.1),
(6,3, 2, 3.0, 2.29 + 2.29 * 0.1),
-- order4 items: product6 (2kg), product7 (4pcs)
(7,4, 6, 2.0, 2.49 + 2.49 * 0.1),
(8,4, 7, 4.0, 4.50 + 4.50 * 0.1),
-- order5 items: product1 (1kg), product8 (2kg), product9 (5kg)
(9,5, 1, 1.0, 3.49 + 3.49 * 0.1),
(10,5, 8, 2.0, 6.49 + 6.49 * 0.1),
(11,5, 9, 5.0, 12.99 + 12.99 * 0.1),
-- order6 items: product5 (1kg), product2 (6kg), product4 (20kg), product10 (3kg)
(12,6, 5, 1.0, 5.99 + 5.99 * 0.1),
(13,6, 2, 6.0, 2.29 + 2.29 * 0.1),
(14,6, 4, 20.0, 7.49 + 7.49 * 0.1),
(15,6, 10, 3.0, 9.99 + 9.99 * 0.1)
ON CONFLICT DO NOTHING;
