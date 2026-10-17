CREATE TABLE category (
    id        SERIAL PRIMARY KEY,
    name      VARCHAR(50) NOT NULL,
    parent_id INT REFERENCES category(id) ON DELETE SET NULL
);

CREATE TABLE brand (
    id   SERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE product (
    id          SERIAL PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    model       VARCHAR(50),
    description TEXT,
    price       NUMERIC(7,2) NOT NULL CHECK (price >= 0),
    stock       INT NOT NULL DEFAULT 0 CHECK (stock >= 0),
    specs       JSONB NOT NULL DEFAULT '{}',
    brand_id    INT REFERENCES brand(id),
    category_id INT REFERENCES category(id),
    created_at  TIMESTAMP NOT NULL DEFAULT now()
);
CREATE INDEX idx_product_category ON product(category_id);
CREATE INDEX idx_product_brand ON product(brand_id);

CREATE TABLE product_image (
    id         SERIAL PRIMARY KEY,
    product_id INT NOT NULL REFERENCES product(id) ON DELETE CASCADE,
    path       VARCHAR(255) NOT NULL,
    sort_order INT NOT NULL DEFAULT 0
);

CREATE TABLE users (
    id            SERIAL PRIMARY KEY,
    first_name    VARCHAR(50) NOT NULL,
    last_name     VARCHAR(50) NOT NULL,
    email         VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    role          VARCHAR(10) NOT NULL DEFAULT 'USER' CHECK (role IN ('USER', 'ADMIN')),
    phone         VARCHAR(20),
    birth_date    DATE
);

CREATE TABLE review (
    id           SERIAL PRIMARY KEY,
    product_id   INT NOT NULL REFERENCES product(id) ON DELETE CASCADE,
    user_id      INT NOT NULL REFERENCES users(id),
    parent_id    INT REFERENCES review(id) ON DELETE CASCADE,
    text         TEXT NOT NULL,
    rating       INT CHECK (rating BETWEEN 1 AND 5),
    published_at TIMESTAMP NOT NULL DEFAULT now()
);
CREATE INDEX idx_review_product ON review(product_id);

CREATE TABLE cart (
    id      SERIAL PRIMARY KEY,
    user_id INT NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE cart_item (
    id         SERIAL PRIMARY KEY,
    cart_id    INT NOT NULL REFERENCES cart(id) ON DELETE CASCADE,
    product_id INT NOT NULL REFERENCES product(id),
    quantity   INT NOT NULL CHECK (quantity > 0),
    UNIQUE (cart_id, product_id)
);

CREATE TABLE orders (
    id               SERIAL PRIMARY KEY,
    user_id          INT NOT NULL REFERENCES users(id),
    status           VARCHAR(12) NOT NULL DEFAULT 'NEW'
                     CHECK (status IN ('NEW', 'PAID', 'SHIPPED', 'DONE', 'CANCELLED')),
    total            NUMERIC(10,2) NOT NULL,
    delivery_address VARCHAR(200) NOT NULL,
    created_at       TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE order_item (
    id         SERIAL PRIMARY KEY,
    order_id   INT NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    product_id INT NOT NULL REFERENCES product(id),
    quantity   INT NOT NULL CHECK (quantity > 0),
    price      NUMERIC(7,2) NOT NULL
);
CREATE INDEX idx_order_item_order ON order_item(order_id);
