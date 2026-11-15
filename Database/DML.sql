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