-- ROLES
INSERT INTO roles (role_name)
VALUES ('USER'), ('ADMIN')
ON CONFLICT (role_name) DO NOTHING;


-- USER
INSERT INTO users (
    first_name, last_name, email, password_hash,
    role_id, phone, active, birth_date
)
VALUES (
    'John', 'Doe', 'user@test.com',
    '$2a$12$xXNyUMdtTmyRKuoOOD7jIuRmp9okF/2Fum2E43ZUO7gpX4HV31b02',
    (SELECT id FROM roles WHERE role_name = 'USER'),
    '+421900111222', true, '2000-05-15'
);

-- ADMIN
INSERT INTO users (
    first_name, last_name, email, password_hash,
    role_id, phone, active, birth_date
)
VALUES (
    'Admin', 'Administrator', 'admin@test.com',
    '$2a$12$W.0LnZSSM5j9hDyIfd0Jw.voAhzee8aGwDWSG8vZVw.Icp2G9r1gG',
    (SELECT id FROM roles WHERE role_name = 'ADMIN'),
    '+421900333444', true, '1995-01-10'
);

-- ADDITIONAL USERS
INSERT INTO users (
    first_name, last_name, email, password_hash,
    role_id, phone, active, birth_date
)
VALUES
(
    'Alex', 'Smith', 'alex@test.com',
    '$2a$12$xXNyUMdtTmyRKuoOOD7jIuRmp9okF/2Fum2E43ZUO7gpX4HV31b02',
    (SELECT id FROM roles WHERE role_name = 'USER'),
    '+421900555111', true, '2002-03-12'
),
(
    'Emily', 'Johnson', 'emily@test.com',
    '$2a$12$W.0LnZSSM5j9hDyIfd0Jw.voAhzee8aGwDWSG8vZVw.Icp2G9r1gG',
    (SELECT id FROM roles WHERE role_name = 'USER'),
    '+421900555222', true, '2001-08-25'
);


-- ORDER STATUSES
INSERT INTO status (status)
VALUES ('NEW'), ('PAID'), ('SHIPPED'), ('DONE'), ('CANCELLED')
ON CONFLICT (status) DO NOTHING;


-- CATEGORIES
INSERT INTO category(name, parent_id) VALUES
    ('Phone', NULL),
    ('Laptop', NULL),
    ('Monitor', NULL),
    ('Accessories', NULL)
ON CONFLICT DO NOTHING;

INSERT INTO category(name, parent_id) VALUES
    ('Smartphone', (SELECT id FROM category WHERE name = 'Phone')),
    ('Tablet', (SELECT id FROM category WHERE name = 'Phone')),
    ('Mouse', (SELECT id FROM category WHERE name = 'Accessories')),
    ('Keyboard', (SELECT id FROM category WHERE name = 'Accessories')),
    ('Headset', (SELECT id FROM category WHERE name = 'Accessories')),
    ('Webcam', (SELECT id FROM category WHERE name = 'Accessories')),
    ('Microphone', (SELECT id FROM category WHERE name = 'Accessories')),
    ('Streaming', (SELECT id FROM category WHERE name = 'Accessories'))
ON CONFLICT DO NOTHING;


-- BRANDS
INSERT INTO brand(name) VALUES
    ('Samsung'),
    ('Apple'),
    ('Lenovo'),
    ('ASUS'),
    ('HP'),
    ('Acer'),
    ('Dell'),
    ('LG'),
    ('BenQ'),
    ('AOC'),
    ('Razer'),
    ('Logitech'),
    ('SteelSeries'),
    ('HyperX'),
    ('Keychron'),
    ('Corsair'),
    ('Elgato'),
    ('Anker'),
    ('Blue'),
    ('Xiaomi'),
    ('Google'),
    ('OnePlus'),
    ('Motorola')
ON CONFLICT (name) DO NOTHING;


-- PRODUCTS
INSERT INTO product
(name, model, description, price, stock, specs, brand_id, category_id, active, created_at)
VALUES
(
    'Galaxy S24', 'SM-S921',
    'Samsung Galaxy S24 is a compact flagship smartphone featuring a Dynamic AMOLED display, powerful processor and advanced camera system.',
    799.00, 10,
    '{"RAM":"8GB","Storage":"256GB","Display":"6.2 inch AMOLED","Camera":"50MP","Battery":"4000mAh"}',
    (SELECT id FROM brand WHERE name = 'Samsung'),
    (SELECT id FROM category WHERE name = 'Smartphone'),
    true, '2026-01-01T10:00:00Z'
),
(
    'iPhone 15', 'A3090',
    'Apple iPhone 15 offers a Super Retina XDR OLED display, A16 Bionic processor and advanced dual-camera system.',
    899.00, 0,
    '{"RAM":"6GB","Storage":"128GB","Display":"6.1 inch OLED","CPU":"A16 Bionic","Camera":"48MP"}',
    (SELECT id FROM brand WHERE name = 'Apple'),
    (SELECT id FROM category WHERE name = 'Smartphone'),
    true, '2026-01-01T10:00:00Z'
),
(
    'ThinkPad E14', 'E14 G5',
    'Lenovo ThinkPad E14 is a reliable business laptop designed for productivity, office applications and everyday multitasking.',
    749.50, 5,
    '{"RAM":"16GB","Storage":"512GB SSD","CPU":"Ryzen 5","Display":"14 inch FHD"}',
    (SELECT id FROM brand WHERE name = 'Lenovo'),
    (SELECT id FROM category WHERE name = 'Laptop'),
    true, '2026-01-01T10:00:00Z'
),
(
    'Samsung Galaxy S25', 'SM-S931B',
    'Samsung Galaxy S25 is a premium smartphone with a Dynamic AMOLED display, advanced AI features and powerful performance.',
    899.99, 15,
    '{"RAM":"12GB","Storage":"256GB","Display":"6.2 inch AMOLED 120Hz","CPU":"Snapdragon 8 Elite"}',
    (SELECT id FROM brand WHERE name = 'Samsung'),
    (SELECT id FROM category WHERE name = 'Smartphone'),
    true, '2026-01-01T10:00:00Z'
),
(
    'Logitech G Pro X', '981-000818',
    'Logitech G Pro X is a gaming headset designed for competitive gaming with clear audio and a detachable microphone.',
    119.90, 8,
    '{"Connection":"USB","Type":"Wired","Microphone":"Detachable","Surround":"7.1"}',
    (SELECT id FROM brand WHERE name = 'Logitech'),
    (SELECT id FROM category WHERE name = 'Headset'),
    true, '2026-01-01T10:00:00Z'
),
(
    'Apple MacBook Air M4', 'MW123SL/A',
    'Apple MacBook Air M4 is a lightweight laptop designed for productivity and creative work with a Liquid Retina display.',
    1249.00, 12,
    '{"RAM":"16GB","Storage":"512GB SSD","CPU":"Apple M4","Display":"13.6 inch Liquid Retina"}',
    (SELECT id FROM brand WHERE name = 'Apple'),
    (SELECT id FROM category WHERE name = 'Laptop'),
    true, '2026-01-01T10:00:00Z'
),
(
    'ASUS ROG Strix G16', 'G614JV',
    'ASUS ROG Strix G16 is a high-performance gaming laptop equipped with dedicated NVIDIA graphics and an advanced cooling system.',
    1699.00, 7,
    '{"RAM":"16GB","GPU":"RTX 4060 8GB","Storage":"1TB SSD","CPU":"Intel Core i7"}',
    (SELECT id FROM brand WHERE name = 'ASUS'),
    (SELECT id FROM category WHERE name = 'Laptop'),
    true, '2026-01-01T10:00:00Z'
),
(
    'Lenovo ThinkPad E14', '21E3003QCK',
    'Lenovo ThinkPad E14 is a business-oriented notebook offering reliable performance, a comfortable keyboard and a compact design.',
    899.00, 10,
    '{"RAM":"16GB","Storage":"512GB SSD","CPU":"Ryzen 5","Display":"14 inch IPS"}',
    (SELECT id FROM brand WHERE name = 'Lenovo'),
    (SELECT id FROM category WHERE name = 'Laptop'),
    true, '2026-01-01T10:00:00Z'
),
(
    'HP Pavilion 15', '15-EG3000',
    'HP Pavilion 15 is a versatile laptop suitable for office work, web browsing and multimedia entertainment.',
    749.00, 14,
    '{"RAM":"16GB","Storage":"512GB SSD","Display":"15.6 inch FHD","CPU":"Intel Core i5"}',
    (SELECT id FROM brand WHERE name = 'HP'),
    (SELECT id FROM category WHERE name = 'Laptop'),
    true, '2026-01-01T10:00:00Z'
),
(
    'Acer Nitro V 15', 'ANV15-51',
    'Acer Nitro V 15 is an affordable gaming laptop featuring dedicated NVIDIA graphics and a high-refresh-rate display.',
    1099.00, 9,
    '{"RAM":"16GB","GPU":"RTX 4050 6GB","Storage":"512GB SSD","CPU":"Intel Core i5"}',
    (SELECT id FROM brand WHERE name = 'Acer'),
    (SELECT id FROM category WHERE name = 'Laptop'),
    true, '2026-01-01T10:00:00Z'
),
(
    'Dell UltraSharp U2723QE', 'U2723QE',
    'Dell UltraSharp U2723QE is a professional 4K monitor designed for office productivity, photo editing and multimedia work.',
    549.00, 6,
    '{"Resolution":"3840x2160","Size":"27 inch","Panel":"IPS Black","Refresh":"60Hz"}',
    (SELECT id FROM brand WHERE name = 'Dell'),
    (SELECT id FROM category WHERE name = 'Monitor'),
    true, '2026-01-01T10:00:00Z'
),
(
    'LG UltraGear 27GP850', '27GP850-B',
    'LG UltraGear 27GP850 is a gaming monitor with a fast Nano IPS panel, high refresh rate and adaptive synchronization.',
    329.00, 11,
    '{"Resolution":"2560x1440","Size":"27 inch","Panel":"Nano IPS","Refresh":"165Hz"}',
    (SELECT id FROM brand WHERE name = 'LG'),
    (SELECT id FROM category WHERE name = 'Monitor'),
    true, '2026-01-01T10:00:00Z'
),
(
    'Samsung Odyssey G5', 'LS27CG552EUXEN',
    'Samsung Odyssey G5 is a curved gaming monitor designed to provide an immersive gaming experience.',
    249.00, 13,
    '{"Resolution":"2560x1440","Size":"27 inch","Refresh":"165Hz","Curvature":"1000R"}',
    (SELECT id FROM brand WHERE name = 'Samsung'),
    (SELECT id FROM category WHERE name = 'Monitor'),
    true, '2026-01-01T10:00:00Z'
),
(
    'BenQ GW2480', 'GW2480',
    'BenQ GW2480 is an office monitor featuring an IPS display and eye-care technologies for everyday use.',
    119.00, 20,
    '{"Resolution":"1920x1080","Size":"24 inch","Panel":"IPS","Refresh":"60Hz"}',
    (SELECT id FROM brand WHERE name = 'BenQ'),
    (SELECT id FROM category WHERE name = 'Monitor'),
    true, '2026-01-01T10:00:00Z'
),
(
    'AOC Gaming 24G2SP', '24G2SPAE',
    'AOC Gaming 24G2SP is a budget-friendly gaming monitor with a high refresh rate and fast response time.',
    159.00, 15,
    '{"Resolution":"1920x1080","Size":"24 inch","Panel":"IPS","Refresh":"165Hz"}',
    (SELECT id FROM brand WHERE name = 'AOC'),
    (SELECT id FROM category WHERE name = 'Monitor'),
    true, '2026-01-01T10:00:00Z'
),
(
    'Razer DeathAdder V3', 'RZ01-04640100',
    'Razer DeathAdder V3 is an ergonomic gaming mouse with a lightweight construction and precise optical sensor.',
    69.90, 25,
    '{"Connection":"USB","DPI":"30000","Weight":"59g","Buttons":"6"}',
    (SELECT id FROM brand WHERE name = 'Razer'),
    (SELECT id FROM category WHERE name = 'Mouse'),
    true, '2026-01-01T10:00:00Z'
),
(
    'Logitech MX Master 3S', '910-006559',
    'Logitech MX Master 3S is a premium wireless mouse designed for productivity with customizable buttons and an ergonomic shape.',
    99.90, 18,
    '{"Connection":"Bluetooth","DPI":"8000","Buttons":"7","Battery":"Rechargeable"}',
    (SELECT id FROM brand WHERE name = 'Logitech'),
    (SELECT id FROM category WHERE name = 'Mouse'),
    true, '2026-01-01T10:00:00Z'
),
(
    'SteelSeries Rival 5', '62551',
    'SteelSeries Rival 5 is a versatile gaming mouse featuring customizable buttons and RGB lighting.',
    59.90, 14,
    '{"Connection":"USB","DPI":"18000","Buttons":"9","Weight":"85g"}',
    (SELECT id FROM brand WHERE name = 'SteelSeries'),
    (SELECT id FROM category WHERE name = 'Mouse'),
    true, '2026-01-01T10:00:00Z'
),
(
    'HyperX Alloy Origins', 'HX-KB6RDX-US',
    'HyperX Alloy Origins is a mechanical gaming keyboard with responsive switches and customizable RGB lighting.',
    109.90, 9,
    '{"Connection":"USB-C","Switches":"Red","Layout":"US","Lighting":"RGB"}',
    (SELECT id FROM brand WHERE name = 'HyperX'),
    (SELECT id FROM category WHERE name = 'Keyboard'),
    true, '2026-01-01T10:00:00Z'
),
(
    'Keychron K8 Pro', 'K8P-H3',
    'Keychron K8 Pro is a wireless mechanical keyboard with a compact tenkeyless layout and customizable keys.',
    119.00, 8,
    '{"Connection":"Bluetooth, USB-C","Layout":"TKL","Switches":"Brown","Lighting":"RGB"}',
    (SELECT id FROM brand WHERE name = 'Keychron'),
    (SELECT id FROM category WHERE name = 'Keyboard'),
    true, '2026-01-01T10:00:00Z'
),
(
    'Corsair K70 RGB Pro', 'CH-9109410-NA',
    'Corsair K70 RGB Pro is a mechanical gaming keyboard with responsive switches and customizable RGB lighting.',
    169.90, 5,
    '{"Connection":"USB-C","Switches":"Cherry MX","RGB":"Yes","Layout":"Full Size"}',
    (SELECT id FROM brand WHERE name = 'Corsair'),
    (SELECT id FROM category WHERE name = 'Keyboard'),
    true, '2026-01-01T10:00:00Z'
),
(
    'Elgato Stream Deck MK.2', '10GBA9901',
    'Elgato Stream Deck MK.2 is a customizable control panel with programmable LCD keys for streaming and content creation.',
    149.00, 6,
    '{"Keys":"15 LCD Keys","Connection":"USB-C","Software":"Stream Deck"}',
    (SELECT id FROM brand WHERE name = 'Elgato'),
    (SELECT id FROM category WHERE name = 'Streaming'),
    true, '2026-01-01T10:00:00Z'
),
(
    'Logitech C920 HD Pro', '960-001055',
    'Logitech C920 HD Pro is a Full HD webcam designed for video calls, online meetings and streaming.',
    79.90, 22,
    '{"Resolution":"1080p","FPS":"30","Connection":"USB-A","Microphone":"Stereo"}',
    (SELECT id FROM brand WHERE name = 'Logitech'),
    (SELECT id FROM category WHERE name = 'Webcam'),
    true, '2026-01-01T10:00:00Z'
),
(
    'Anker PowerConf C200', 'A3369',
    'Anker PowerConf C200 is a compact webcam designed for professional video conferences with high-resolution video.',
    69.90, 10,
    '{"Resolution":"2K","Microphone":"Dual","Connection":"USB-C","Privacy":"Privacy Cover"}',
    (SELECT id FROM brand WHERE name = 'Anker'),
    (SELECT id FROM category WHERE name = 'Webcam'),
    true, '2026-01-01T10:00:00Z'
),
(
    'Blue Yeti', '988-000100',
    'Blue Yeti is a USB condenser microphone designed for podcasting, streaming and voice recording.',
    119.00, 7,
    '{"Connection":"USB","Type":"Condenser","Polar Patterns":"4","Controls":"Gain, Mute, Volume"}',
    (SELECT id FROM brand WHERE name = 'Blue'),
    (SELECT id FROM category WHERE name = 'Microphone'),
    true, '2026-01-01T10:00:00Z'
),
(
    'Apple iPhone 16', 'MYE93SX/A',
    'Apple iPhone 16 is a modern smartphone featuring an advanced dual-camera system and powerful A18 processor.',
    899.00, 12,
    '{"RAM":"8GB","Storage":"128GB","Display":"6.1 inch OLED","CPU":"A18","Camera":"48MP"}',
    (SELECT id FROM brand WHERE name = 'Apple'),
    (SELECT id FROM category WHERE name = 'Smartphone'),
    true, '2026-01-01T10:00:00Z'
),
(
    'Xiaomi Redmi Note 14 Pro', 'MZB0IYAEU',
    'Xiaomi Redmi Note 14 Pro is a mid-range smartphone offering a high-resolution camera, AMOLED display and large battery.',
    349.00, 20,
    '{"RAM":"8GB","Storage":"256GB","Camera":"200MP","Display":"6.67 inch AMOLED","Battery":"5500mAh"}',
    (SELECT id FROM brand WHERE name = 'Xiaomi'),
    (SELECT id FROM category WHERE name = 'Smartphone'),
    true, '2026-01-01T10:00:00Z'
),
(
    'Google Pixel 9', 'GA05843-GB',
    'Google Pixel 9 is a smartphone focused on photography and artificial intelligence features with a clean Android experience.',
    799.00, 8,
    '{"RAM":"12GB","Storage":"128GB","Camera":"50MP","CPU":"Google Tensor G4","Display":"6.3 inch OLED"}',
    (SELECT id FROM brand WHERE name = 'Google'),
    (SELECT id FROM category WHERE name = 'Smartphone'),
    true, '2026-01-01T10:00:00Z'
),
(
    'OnePlus 13', 'CPH2649',
    'OnePlus 13 is a flagship smartphone featuring a high-performance processor, advanced camera system and fast charging.',
    999.00, 6,
    '{"RAM":"16GB","Storage":"512GB","Battery":"6000mAh","CPU":"Snapdragon 8 Elite","Display":"6.82 inch AMOLED"}',
    (SELECT id FROM brand WHERE name = 'OnePlus'),
    (SELECT id FROM category WHERE name = 'Smartphone'),
    true, '2026-01-01T10:00:00Z'
),
(
    'Motorola Edge 50 Neo', 'PB3T0000SE',
    'Motorola Edge 50 Neo is a compact smartphone with a pOLED display, versatile camera system and fast charging.',
    399.00, 11,
    '{"RAM":"12GB","Storage":"512GB","Display":"6.4 inch pOLED","Refresh":"120Hz","Camera":"50MP"}',
    (SELECT id FROM brand WHERE name = 'Motorola'),
    (SELECT id FROM category WHERE name = 'Smartphone'),
    true, '2026-01-01T10:00:00Z'
),
(
    'Apple iPad Air M3', 'MC9W4HC/A',
    'Apple iPad Air M3 is a powerful tablet designed for studying, entertainment and creative applications.',
    749.00, 0,
    '{"Storage":"128GB","Display":"11 inch Liquid Retina","CPU":"Apple M3","Camera":"12MP"}',
    (SELECT id FROM brand WHERE name = 'Apple'),
    (SELECT id FROM category WHERE name = 'Tablet'),
    true, '2026-01-01T10:00:00Z'
),

-- Additional products
(
    'ASUS TUF Gaming A15', 'FA507NV',
    'ASUS TUF Gaming A15 is a durable gaming laptop designed for demanding games and multitasking.',
    1199.00, 8,
    '{"RAM":"16GB","Storage":"512GB SSD","CPU":"Ryzen 7","GPU":"RTX 4060 8GB","Display":"15.6 inch 144Hz"}',
    (SELECT id FROM brand WHERE name = 'ASUS'),
    (SELECT id FROM category WHERE name = 'Laptop'),
    true, '2026-01-01T10:00:00Z'
),
(
    'Samsung Galaxy Tab S9', 'SM-X710',
    'Samsung Galaxy Tab S9 is a premium Android tablet with a Dynamic AMOLED display and S Pen support.',
    699.00, 9,
    '{"RAM":"8GB","Storage":"128GB","Display":"11 inch AMOLED 120Hz","CPU":"Snapdragon 8 Gen 2","Accessory":"S Pen"}',
    (SELECT id FROM brand WHERE name = 'Samsung'),
    (SELECT id FROM category WHERE name = 'Tablet'),
    true, '2026-01-01T10:00:00Z'
),
(
    'Apple Magic Mouse', 'MK2E3ZM/A',
    'Apple Magic Mouse is a wireless mouse designed for Mac computers with a multi-touch surface and gesture support.',
    79.00, 16,
    '{"Connection":"Bluetooth","Sensor":"Optical","Controls":"Multi-Touch Surface","Battery":"Rechargeable"}',
    (SELECT id FROM brand WHERE name = 'Apple'),
    (SELECT id FROM category WHERE name = 'Mouse'),
    true, '2026-01-01T10:00:00Z'
),
(
    'Dell Inspiron 16', '5630',
    'Dell Inspiron 16 is a versatile laptop designed for productivity, entertainment and everyday computing.',
    899.00, 7,
    '{"RAM":"16GB","Storage":"512GB SSD","CPU":"Intel Core i7","Display":"16 inch FHD+"}',
    (SELECT id FROM brand WHERE name = 'Dell'),
    (SELECT id FROM category WHERE name = 'Laptop'),
    true, '2026-01-01T10:00:00Z'
),
(
    'LG 27UP850', '27UP850-W',
    'LG 27UP850 is a 4K UHD monitor designed for professional work, content creation and entertainment.',
    379.00, 10,
    '{"Resolution":"3840x2160","Size":"27 inch","Panel":"IPS","Refresh":"60Hz","HDR":"HDR400"}',
    (SELECT id FROM brand WHERE name = 'LG'),
    (SELECT id FROM category WHERE name = 'Monitor'),
    true, '2026-01-01T10:00:00Z'
),
(
    'Acer Aspire 5', 'A515-58M',
    'Acer Aspire 5 is an everyday laptop suitable for students, office workers and home users.',
    649.00, 13,
    '{"RAM":"16GB","Storage":"512GB SSD","CPU":"Intel Core i5","Display":"15.6 inch FHD"}',
    (SELECT id FROM brand WHERE name = 'Acer'),
    (SELECT id FROM category WHERE name = 'Laptop'),
    true, '2026-01-01T10:00:00Z'
),
(
    'Razer BlackWidow V4', 'RZ03-04690100',
    'Razer BlackWidow V4 is a mechanical gaming keyboard featuring customizable RGB lighting and programmable keys.',
    189.90, 6,
    '{"Connection":"USB-C","Switches":"Mechanical Green","Layout":"Full Size","Lighting":"Razer Chroma RGB"}',
    (SELECT id FROM brand WHERE name = 'Razer'),
    (SELECT id FROM category WHERE name = 'Keyboard'),
    true, '2026-01-01T10:00:00Z'
),
(
    'HyperX Cloud III', '727A8AA',
    'HyperX Cloud III is a comfortable gaming headset designed for long gaming sessions with powerful audio drivers.',
    99.90, 12,
    '{"Connection":"USB-C, USB-A, 3.5mm","Type":"Wired","Drivers":"53mm","Microphone":"Detachable"}',
    (SELECT id FROM brand WHERE name = 'HyperX'),
    (SELECT id FROM category WHERE name = 'Headset'),
    true, '2026-01-01T10:00:00Z'
),
(
    'Keychron K2 Pro', 'K2P-H1',
    'Keychron K2 Pro is a compact mechanical keyboard with wireless connectivity and customizable keys.',
    109.00, 9,
    '{"Connection":"Bluetooth, USB-C","Layout":"75%","Switches":"Brown","Lighting":"RGB"}',
    (SELECT id FROM brand WHERE name = 'Keychron'),
    (SELECT id FROM category WHERE name = 'Keyboard'),
    true, '2026-01-01T10:00:00Z'
),
(
    'BenQ MOBIUZ EX2710Q', 'EX2710Q',
    'BenQ MOBIUZ EX2710Q is a gaming monitor with QHD resolution, high refresh rate and integrated speakers.',
    299.00, 5,
    '{"Resolution":"2560x1440","Size":"27 inch","Panel":"IPS","Refresh":"165Hz","Audio":"Integrated Speakers"}',
    (SELECT id FROM brand WHERE name = 'BenQ'),
    (SELECT id FROM category WHERE name = 'Monitor'),
    true, '2026-01-01T10:00:00Z'
),
(
    'Google Pixel Buds Pro 2', 'GA05762',
    'Google Pixel Buds Pro 2 are wireless earbuds designed for everyday listening and communication with active noise cancellation.',
    229.00, 14,
    '{"Connection":"Bluetooth","Type":"Wireless Earbuds","Noise Cancellation":"Active ANC","Audio":"Spatial Audio"}',
    (SELECT id FROM brand WHERE name = 'Google'),
    (SELECT id FROM category WHERE name = 'Headset'),
    true, '2026-01-01T10:00:00Z'
);


-- IMAGES
INSERT INTO "product_image" ("product_id", "path", "sort_order")
SELECT p.id, img.path, img.sort_order
FROM product p
         JOIN (VALUES
                   ('Galaxy S24', 'foto_paz1c/galaxy-24-1.jpg', 0),
                   ('Galaxy S24', 'foto_paz1c/galaxy-24-2.jpg', 1),
                   ('Galaxy S24', 'foto_paz1c/galaxy-24-3.jpg', 2),

                   ('iPhone 15', 'foto_paz1c/iphone-15-pro-1.jpg', 0),
                   ('iPhone 15', 'foto_paz1c/iphone-15-pro-2.jpg', 1),
                   ('iPhone 15', 'foto_paz1c/iphone-15-pro-3.jpg', 2),

                   ('ThinkPad E14', 'foto_paz1c/ThinkPad E14-1.jpeg', 0),
                   ('ThinkPad E14', 'foto_paz1c/ThinkPad E14-2.jpg', 1),
                   ('ThinkPad E14', 'foto_paz1c/ThinkPad E14-3.jpg', 2),

                   ('Acer Aspire 5', 'foto_paz1c/Acer Aspire 5.jpg', 0),
                   ('Acer Nitro V 15', 'foto_paz1c/Acer Nitro v 15.jpg', 0),
                   ('Anker PowerConf C200', 'foto_paz1c/Anker PowerConf C200.jpg', 0),
                   ('AOC Gaming 24G2SP', 'foto_paz1c/AOC Gaming 24G2SP.jpg', 0),
                   ('Apple iPad Air M3', 'foto_paz1c/Apple iPad Air M3.jpg', 0),
                   ('Apple iPhone 16', 'foto_paz1c/Apple iPhone 16.jpg', 0),
                   ('Apple MacBook Air M4', 'foto_paz1c/Apple MacBook Air M4.jpg', 0),
                   ('Apple Magic Mouse', 'foto_paz1c/Apple Magic Mouse.jpg', 0),
                   ('ASUS ROG Strix G16', 'foto_paz1c/ASUS ROG Strix G16.jpg', 0),
                   ('ASUS TUF Gaming A15', 'foto_paz1c/ASUS TUF Gaming A15.png', 0),
                   ('BenQ GW2480', 'foto_paz1c/BenQ GW2480.jpg', 0),
                   ('BenQ MOBIUZ EX2710Q', 'foto_paz1c/BenQ MOBIUZ EX2710Q.jpg', 0),
                   ('Blue Yeti', 'foto_paz1c/Blue Yeti.jpg', 0),
                   ('Corsair K70 RGB Pro', 'foto_paz1c/Corsair K70 RGB Pro.jpg', 0),
                   ('Dell Inspiron 16', 'foto_paz1c/Dell Inspiron 16.jpg', 0),
                   ('Dell UltraSharp U2723QE', 'foto_paz1c/Dell UltraSharp U2723QE.jpg', 0),
                   ('Elgato Stream Deck MK.2', 'foto_paz1c/Elgato Stream Deck MK.2.jpg', 0),
                   ('Google Pixel 9', 'foto_paz1c/Google Pixel 9.jpg', 0),
                   ('Google Pixel Buds Pro 2', 'foto_paz1c/Google Pixel Buds Pro 2.jpg', 0),
                   ('HP Pavilion 15', 'foto_paz1c/Hp Pavilion 15.jpg', 0),
                   ('HyperX Alloy Origins', 'foto_paz1c/HyperX Alloy Origins.jpg', 0),
                   ('HyperX Cloud III', 'foto_paz1c/HyperX Cloud III.jpg', 0),
                   ('Keychron K2 Pro', 'foto_paz1c/Keychron K2 Pro.jpg', 0),
                   ('Keychron K8 Pro', 'foto_paz1c/Keychron K8 Pro.jpg', 0),
                   ('Lenovo ThinkPad E14', 'foto_paz1c/Lenovo Thinkpad E14.jpg', 0),
                   ('LG 27UP850', 'foto_paz1c/LG 27UP850.jpg', 0),
                   ('LG UltraGear 27GP850', 'foto_paz1c/LG UltraGear 27GP850.jpg', 0),
                   ('Logitech C920 HD Pro', 'foto_paz1c/Logitech C920 HD Pro.jpg', 0),
                   ('Logitech G Pro X', 'foto_paz1c/Logitech G Pro X.jpg', 0),
                   ('Logitech MX Master 3S', 'foto_paz1c/Logitech MX Master 3S.jpg', 0),
                   ('Motorola Edge 50 Neo', 'foto_paz1c/Motorola Edge 50 Neo.jpg', 0),
                   ('OnePlus 13', 'foto_paz1c/OnePlus 13.jpg', 0),
                   ('Razer BlackWidow V4', 'foto_paz1c/Razer BlackWindow V4.jpg', 0),
                   ('Razer DeathAdder V3', 'foto_paz1c/Razer DeathAdder V3.jpg', 0),
                   ('Samsung Galaxy S25', 'foto_paz1c/Samsung Galaxy S25.jpg', 0),
                   ('Samsung Galaxy Tab S9', 'foto_paz1c/Samsung Galaxy Tab S9.jpg', 0),
                   ('Samsung Odyssey G5', 'foto_paz1c/Samsung Odyssey G5.jpg', 0),
                   ('SteelSeries Rival 5', 'foto_paz1c/SteelSeries Rival 5.jpg', 0),
                   ('Xiaomi Redmi Note 14 Pro', 'foto_paz1c/Xiaomi Redmi Note 14 Pro.jpg', 0)
) AS img(product_name, path, sort_order) ON p.name = img.product_name;


-- REVIEWS
INSERT INTO review (product_id, user_id, parent_id, text, rating, published_at)
VALUES
(
    (SELECT id FROM product WHERE model = 'SM-S921'),
    (SELECT id FROM users WHERE email = 'user@test.com'),
    NULL,
    'Great phone with an excellent camera and smooth performance. The size is perfect for everyday use.',
    5, '2026-02-10 14:30:00'
),
(
    (SELECT id FROM product WHERE model = 'SM-S921'),
    (SELECT id FROM users WHERE email = 'alex@test.com'),
    NULL,
    'Very good smartphone overall. Battery life could be a little better, but everything else works perfectly.',
    4, '2026-02-15 10:20:00'
),
(
    (SELECT id FROM product WHERE model = 'A3090'),
    (SELECT id FROM users WHERE email = 'emily@test.com'),
    NULL,
    'Beautiful design, great display and very reliable performance. The camera takes amazing photos.',
    5, '2026-02-18 16:45:00'
),
(
    (SELECT id FROM product WHERE model = 'E14 G5'),
    (SELECT id FROM users WHERE email = 'user@test.com'),
    NULL,
    'Solid laptop for studying and office work. The keyboard is comfortable and performance is good.',
    5, '2026-02-20 09:15:00'
),
(
    (SELECT id FROM product WHERE model = 'SM-S931B'),
    (SELECT id FROM users WHERE email = 'alex@test.com'),
    NULL,
    'Fast, compact and easy to use. The display is excellent and the battery lasts throughout the day.',
    5, '2026-02-22 12:00:00'
),
(
    (SELECT id FROM product WHERE model = '981-000818'),
    (SELECT id FROM users WHERE email = 'emily@test.com'),
    NULL,
    'Comfortable headset with clear sound and a good microphone. Works great for gaming and calls.',
    4, '2026-02-25 18:30:00'
),
(
    (SELECT id FROM product WHERE model = 'MW123SL/A'),
    (SELECT id FROM users WHERE email = 'user@test.com'),
    NULL,
    'Excellent laptop. Very lightweight, silent and fast. Perfect for everyday work and travelling.',
    5, '2026-03-01 11:10:00'
),
(
    (SELECT id FROM product WHERE model = 'G614JV'),
    (SELECT id FROM users WHERE email = 'alex@test.com'),
    NULL,
    'Great gaming performance and a nice display. It can get quite loud under heavy load.',
    4, '2026-03-04 15:40:00'
),
(
    (SELECT id FROM product WHERE model = 'U2723QE'),
    (SELECT id FROM users WHERE email = 'emily@test.com'),
    NULL,
    'Fantastic 4K monitor with accurate colours. Very useful for programming and productivity.',
    5, '2026-03-08 13:25:00'
),
(
    (SELECT id FROM product WHERE model = '27GP850-B'),
    (SELECT id FROM users WHERE email = 'alex@test.com'),
    NULL,
    'Good gaming monitor with smooth motion and vivid colours. The stand takes up quite a lot of desk space.',
    4, '2026-03-12 17:00:00'
),
(
    (SELECT id FROM product WHERE model = 'RZ01-04640100'),
    (SELECT id FROM users WHERE email = 'user@test.com'),
    NULL,
    'Very comfortable mouse and extremely responsive sensor. Great for both gaming and everyday use.',
    5, '2026-03-15 08:50:00'
),
(
    (SELECT id FROM product WHERE model = '910-006559'),
    (SELECT id FROM users WHERE email = 'emily@test.com'),
    NULL,
    'Excellent productivity mouse with useful buttons and a comfortable shape. A little expensive, but worth it.',
    5, '2026-03-18 19:20:00'
);
