INSERT INTO category(name, parent_id)
VALUES('Monitors', NULL),
('Accessories', NULL);


INSERT INTO brand(name)
VALUES ('ASUS'), ('HP'), ('Acer'), ('Dell'), ('LG'), ('BenQ'), ('Other');


INSERT INTO roles (role_name)
VALUES ('USER'), ('ADMIN')
ON CONFLICT (role_name) DO NOTHING;


INSERT INTO status (status)
VALUES ('CART'),('NEW'),('PAID'),('SHIPPED'),('DONE'),('CANCELLED')
ON CONFLICT (status) DO NOTHING;


INSERT INTO category(name, parent_id) VALUES ('Phone', NULL), ('Laptop', NULL), ('Smartphone', 1);


INSERT INTO brand(name) VALUES ('Samsung'), ('Apple'), ('Lenovo');


INSERT INTO product(name, model, description, price, stock, specs, brand_id, category_id) VALUES
 ('Galaxy S24', 'SM-S921', 'Smartphone', 799.00, 10, '{"ram":"8GB","storage":"256GB"}', 1, 3),
 ('iPhone 15', 'A3090', 'Smartphone', 899.00, 0, '{"ram":"6GB","storage":"128GB"}', 2, 3),
 ('ThinkPad E14', 'E14 G5', 'Laptop', 749.50, 5, '{"ram":"16GB","cpu":"Ryzen 5"}', 3, 2);
INSERT INTO product
(name, model, description, price, stock, specs, brand_id, category_id, active, created_at) VALUES
('Samsung Galaxy S25', 'SM-S931B', 'Smartphone with AMOLED display', 899.99, 15, '{"RAM":"12GB","Storage":"256GB"}', 1, 1, true, '2026-01-01T10:00:00Z'),
('Logitech G Pro X', '981-000818', 'Gaming headset', 119.90, 8, '{"Connection":"USB","Type":"Wired"}', 2, 2, true, '2026-01-01T10:00:00Z'),
('Apple MacBook Air M4', 'MW123SL/A', 'Laptop with Liquid Retina display', 1249.00, 12, '{"RAM":"16GB","Storage":"512GB","CPU":"M4"}', 3, 3, true, '2026-01-01T10:00:00Z'),
('ASUS ROG Strix G16', 'G614JV', 'Gaming laptop with RTX graphics', 1699.00, 7, '{"RAM":"16GB","GPU":"RTX 4060","Storage":"1TB"}', 4, 3, true, '2026-01-01T10:00:00Z'),
('Lenovo ThinkPad E14', '21E3003QCK', 'Business laptop for everyday work', 899.00, 10, '{"RAM":"16GB","Storage":"512GB","CPU":"Ryzen 5"}', 5, 3, true, '2026-01-01T10:00:00Z'),
('HP Pavilion 15', '15-EG3000', 'Laptop for work and entertainment', 749.00, 14, '{"RAM":"16GB","Storage":"512GB","Display":"15.6 inch"}', 6, 3, true, '2026-01-01T10:00:00Z'),
('Acer Nitro V 15', 'ANV15-51', 'Gaming laptop with dedicated graphics', 1099.00, 9, '{"RAM":"16GB","GPU":"RTX 4050","Storage":"512GB"}', 7, 3, true, '2026-01-01T10:00:00Z'),
('Dell UltraSharp U2723QE', 'U2723QE', 'Professional 4K computer monitor', 549.00, 6, '{"Resolution":"4K","Size":"27 inch","Panel":"IPS"}', 8, 4, true, '2026-01-01T10:00:00Z'),
('LG UltraGear 27GP850', '27GP850-B', 'Gaming monitor with high refresh rate', 329.00, 11, '{"Resolution":"2560x1440","Refresh":"165Hz","Panel":"IPS"}', 9, 4, true, '2026-01-01T10:00:00Z'),
('Samsung Odyssey G5', 'LS27CG552EUXEN', 'Curved gaming monitor', 249.00, 13, '{"Resolution":"2560x1440","Refresh":"165Hz","Size":"27 inch"}', 1, 4, true, '2026-01-01T10:00:00Z'),
('BenQ GW2480', 'GW2480', 'Full HD monitor for office work', 119.00, 20, '{"Resolution":"1920x1080","Size":"24 inch","Panel":"IPS"}', 10, 4, true, '2026-01-01T10:00:00Z'),
('AOC Gaming 24G2SP', '24G2SPAE', 'Affordable gaming monitor', 159.00, 15, '{"Resolution":"1920x1080","Refresh":"165Hz","Size":"24 inch"}', 2, 4, true, '2026-01-01T10:00:00Z'),
('Razer DeathAdder V3', 'RZ01-04640100', 'Lightweight gaming mouse', 69.90, 25, '{"Connection":"USB","DPI":"30000","Weight":"59g"}', 4, 5, true, '2026-01-01T10:00:00Z'),
('Logitech MX Master 3S', '910-006559', 'Wireless productivity mouse', 99.90, 18, '{"Connection":"Bluetooth","DPI":"8000","Buttons":"7"}', 2, 5, true, '2026-01-01T10:00:00Z'),
('SteelSeries Rival 5', '62551', 'Gaming mouse with programmable buttons', 59.90, 14, '{"Connection":"USB","DPI":"18000","Buttons":"9"}', 5, 5, true, '2026-01-01T10:00:00Z'),
('HyperX Alloy Origins', 'HX-KB6RDX-US', 'Mechanical gaming keyboard', 109.90, 9, '{"Connection":"USB","Switches":"Red","Layout":"US"}', 6, 5, true, '2026-01-01T10:00:00Z'),
('Keychron K8 Pro', 'K8P-H3', 'Wireless mechanical keyboard', 119.00, 8, '{"Connection":"Bluetooth","Layout":"TKL","Switches":"Brown"}', 7, 5, true, '2026-01-01T10:00:00Z'),
('Corsair K70 RGB Pro', 'CH-9109410-NA', 'Mechanical gaming keyboard with RGB', 169.90, 5, '{"Connection":"USB","Switches":"Cherry MX","RGB":"Yes"}', 8, 5, true, '2026-01-01T10:00:00Z'),
('Elgato Stream Deck MK.2', '10GBA9901', 'Customizable streaming control panel', 149.00, 6, '{"Keys":"15","Connection":"USB-C","Software":"Stream Deck"}', 9, 5, true, '2026-01-01T10:00:00Z'),
('Logitech C920 HD Pro', '960-001055', 'Full HD webcam for video calls', 79.90, 22, '{"Resolution":"1080p","FPS":"30","Connection":"USB"}', 2, 5, true, '2026-01-01T10:00:00Z'),
('Anker PowerConf C200', 'A3369', 'Compact webcam with 2K resolution', 69.90, 10, '{"Resolution":"2K","Microphone":"Dual","Connection":"USB-C"}', 10, 5, true, '2026-01-01T10:00:00Z'),
('Blue Yeti', '988-000100', 'USB microphone for recording and streaming', 119.00, 7, '{"Connection":"USB","Type":"Condenser","Polar Patterns":"4"}', 3, 5, true, '2026-01-01T10:00:00Z'),
('Apple iPhone 16', 'MYE93SX/A', 'Smartphone with advanced camera system', 899.00, 12, '{"RAM":"8GB","Storage":"128GB","Display":"OLED"}', 3, 1, true, '2026-01-01T10:00:00Z'),
('Xiaomi Redmi Note 14 Pro', 'MZB0IYAEU', 'Mid-range smartphone with high resolution camera', 349.00, 20, '{"RAM":"8GB","Storage":"256GB","Camera":"200MP"}', 7, 1, true, '2026-01-01T10:00:00Z'),
('Google Pixel 9', 'GA05843-GB', 'Smartphone with AI-powered photography', 799.00, 8, '{"RAM":"12GB","Storage":"128GB","Camera":"50MP"}', 10, 1, true, '2026-01-01T10:00:00Z'),
('OnePlus 13', 'CPH2649', 'Flagship smartphone with fast charging', 999.00, 6, '{"RAM":"16GB","Storage":"512GB","Battery":"6000mAh"}', 5, 1, true, '2026-01-01T10:00:00Z'),
('Motorola Edge 50 Neo', 'PB3T0000SE', 'Compact smartphone with OLED display', 399.00, 11, '{"RAM":"12GB","Storage":"512GB","Display":"pOLED"}', 6, 1, true, '2026-01-01T10:00:00Z'),
('Apple iPad Air M3', 'MC9W4HC/A', 'Tablet with powerful Apple processor', 749.00, 0, '{"Storage":"128GB","Display":"11 inch","CPU":"M3"}', 3, 1, true, '2026-01-01T10:00:00Z');
INSERT INTO "product_image" ("product_id", "path", "sort_order") VALUES
-- Galaxy S24 (id = 1)
(1, 'foto_paz1c/galaxy-24-1.jpg', 0),
(1, 'foto_paz1c/galaxy-24-2.jpg', 1),
(1, 'foto_paz1c/galaxy-24-3.jpg', 2),

-- iPhone 15 (id = 2)
(2, 'foto_paz1c/iphone-15-pro-1.jpg', 0),
(2, 'foto_paz1c/iphone-15-pro-2.jpg', 1),
(2, 'foto_paz1c/iphone-15-pro-3.jpg', 2),

-- ThinkPad E14 (id = 3)
(3, 'foto_paz1c/ThinkPad E14-1.jpeg', 0),
(3, 'foto_paz1c/ThinkPad E14-2.jpg', 1),
(3, 'foto_paz1c/ThinkPad E14-3.jpg', 2);