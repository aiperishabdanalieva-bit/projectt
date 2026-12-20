-- Seed data (from products.txt of the console version). Safe to run many times.

INSERT INTO products (id, category, name, brand, price, release_date, status, quantity, discount_percent, description) VALUES
('SKU-1001', 'SMARTPHONE', 'Galaxy S24',     'Samsung',   799.99, '2024-01-17', 'IN_STOCK',     12, 5,  'Compact flagship with a bright 6.2" AMOLED display, triple camera and all-day battery.'),
('SKU-1002', 'SMARTPHONE', 'iPhone 15',      'Apple',     999.00, '2023-09-22', 'IN_STOCK',      8, 0,  'Dynamic Island, 48 MP main camera and USB-C charging.'),
('SKU-1003', 'SMARTPHONE', 'Redmi Note 13',  'Xiaomi',    249.50, '2024-01-04', 'IN_STOCK',     25, 10, 'Great value phone with a 120 Hz AMOLED screen and fast charging.'),
('SKU-1004', 'SMARTPHONE', 'Pixel 8',        'Google',    699.00, '2023-10-12', 'ACCEPTANCE',   10, 0,  'Clean Android experience and one of the best cameras in its class.'),
('SKU-1010', 'SMARTPHONE', 'Galaxy A54',     'Samsung',   449.00, '2023-03-15', 'IN_STOCK',     15, 0,  'Water-resistant mid-range phone with a stabilised 50 MP camera.'),
('SKU-1011', 'SMARTPHONE', '13T',            'Xiaomi',    599.99, '2023-09-26', 'ACCEPTANCE',   20, 0,  'Leica-tuned cameras and 144 Hz display.'),
('SKU-2001', 'LAPTOP',     'ThinkPad E14',   'Lenovo',    950.00, '2023-09-01', 'IN_STOCK',      6, 0,  'Reliable business laptop with a comfortable keyboard and solid build.'),
('SKU-2002', 'LAPTOP',     'ROG Strix G16',  'Asus',     1799.00, '2023-06-15', 'IN_STOCK',      3, 12, 'Gaming powerhouse with a high refresh rate screen and dedicated graphics.'),
('SKU-2003', 'LAPTOP',     'MacBook Air 13', 'Apple',    1099.00, '2024-03-08', 'ACCEPTANCE',    5, 0,  'Thin, silent and light laptop with an all-day battery.'),
('SKU-2004', 'LAPTOP',     'IdeaPad Slim 3', 'Lenovo',    520.00, '2022-11-20', 'OUT_OF_STOCK',  0, 0,  'Everyday laptop for study and office work.'),
('SKU-2010', 'LAPTOP',     'Acer Nitro 5',   'Acer',     1250.00, '2023-02-10', 'IN_STOCK',      4, 0,  'Affordable gaming laptop with a dedicated GPU.'),
('SKU-3001', 'TELEVISION', 'Bravia X80L',    'Sony',     1200.00, '2023-05-10', 'IN_STOCK',      4, 0,  '4K HDR TV with natural colours and Google TV.'),
('SKU-3002', 'TELEVISION', 'OLED C3',        'LG',       1700.00, '2023-03-20', 'ACCEPTANCE',    3, 0,  'Perfect blacks and infinite contrast of a self-lit OLED panel.'),
('SKU-3003', 'TELEVISION', 'Q60C',           'Samsung',   650.00, '2023-04-12', 'IN_STOCK',      7, 20, 'QLED colour volume at an affordable price.'),
('SKU-3004', 'TELEVISION', 'Old Plasma 42',  'Panasonic', 300.00, '2015-01-01', 'DISCONTINUED',  0, 0,  'Legacy model, no longer sold.'),
('SKU-3010', 'TELEVISION', 'TCL C645',       'TCL',       499.00, '2023-06-01', 'IN_STOCK',      9, 0,  'Big QLED screen for movies and sports.'),
('SKU-3011', 'TELEVISION', 'S90C',           'Samsung',  2100.00, '2023-04-05', 'ACCEPTANCE',    2, 0,  'Premium QD-OLED TV for home cinema.')
ON CONFLICT DO NOTHING;

INSERT INTO smartphones (product_id, storage_gb, color) VALUES
('SKU-1001', 256, 'Black'),
('SKU-1002', 128, 'Blue'),
('SKU-1003', 128, 'Green'),
('SKU-1004', 128, 'Gray'),
('SKU-1010', 128, 'Violet'),
('SKU-1011', 256, 'Blue')
ON CONFLICT DO NOTHING;

INSERT INTO laptops (product_id, ram_gb, has_gpu) VALUES
('SKU-2001', 16, FALSE),
('SKU-2002', 32, TRUE),
('SKU-2003',  8, FALSE),
('SKU-2004',  8, FALSE),
('SKU-2010', 16, TRUE)
ON CONFLICT DO NOTHING;

INSERT INTO televisions (product_id, diagonal_inch, panel_type) VALUES
('SKU-3001', 55, 'LED'),
('SKU-3002', 65, 'OLED'),
('SKU-3003', 43, 'QLED'),
('SKU-3004', 42, 'LED'),
('SKU-3010', 50, 'QLED'),
('SKU-3011', 65, 'OLED')
ON CONFLICT DO NOTHING;

INSERT INTO customers (name, phone) VALUES
('Aigerim Demo', '+996 555 111222'),
('Timur Demo',   '+996 700 333444')
ON CONFLICT DO NOTHING;

-- Demo password for both demo customers: demo123 (stored only as a PBKDF2 hash)
UPDATE customers SET password_hash = 'pbkdf2$120000$gvgF/02LyZu1SXh9N07A4w==$zswM85Q8XnFoKGU7Te0Xu1/d/tdZDvK11Zng5l8w8YU='
WHERE phone = '+996 555 111222' AND password_hash IS NULL;
UPDATE customers SET password_hash = 'pbkdf2$120000$yO6RQMU+2zoBZxPZt/fFow==$CzmVy09i0NF9WnvxPdIoV48VXEKdwH86iUsg+zyaZiw='
WHERE phone = '+996 700 333444' AND password_hash IS NULL;
