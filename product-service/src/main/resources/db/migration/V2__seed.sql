-- Flyway migration V2: demo data.

INSERT INTO categories (name) VALUES
    ('Electronics'),
    ('Books'),
    ('Home & Kitchen');

INSERT INTO products (name, description, price, stock, category_id) VALUES
    ('Wireless Headphones', 'Over-ear Bluetooth headphones with active noise cancelling.', 89.99, 25,
        (SELECT id FROM categories WHERE name = 'Electronics')),
    ('Mechanical Keyboard', 'Tenkeyless keyboard with hot-swappable switches.', 129.00, 15,
        (SELECT id FROM categories WHERE name = 'Electronics')),
    ('USB-C Charger 65W', 'Compact GaN charger for laptops and phones.', 39.90, 50,
        (SELECT id FROM categories WHERE name = 'Electronics')),
    ('27" 4K Monitor', 'IPS panel, USB-C input with 90W power delivery.', 349.00, 8,
        (SELECT id FROM categories WHERE name = 'Electronics')),
    ('Java Fundamentals', 'A practical introduction to modern Java (records, streams, virtual threads).', 39.99, 30,
        (SELECT id FROM categories WHERE name = 'Books')),
    ('Designing Microservices', 'Service boundaries, data ownership and communication patterns.', 44.50, 12,
        (SELECT id FROM categories WHERE name = 'Books')),
    ('SQL Pocket Guide', 'Quick reference for everyday SQL.', 19.90, 40,
        (SELECT id FROM categories WHERE name = 'Books')),
    ('Espresso Machine', '15-bar pump espresso machine with steam wand.', 249.00, 5,
        (SELECT id FROM categories WHERE name = 'Home & Kitchen')),
    ('Chef''s Knife', '20 cm stainless steel chef''s knife.', 59.95, 20,
        (SELECT id FROM categories WHERE name = 'Home & Kitchen')),
    ('Cast Iron Skillet', 'Pre-seasoned 26 cm skillet. Low stock: handy for testing the stock check.', 34.00, 2,
        (SELECT id FROM categories WHERE name = 'Home & Kitchen')),
    ('Pour-Over Kettle', 'Gooseneck kettle. Out of stock on purpose.', 42.00, 0,
        (SELECT id FROM categories WHERE name = 'Home & Kitchen'));
