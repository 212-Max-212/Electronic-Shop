CREATE TABLE category (
    id        BIGSERIAL PRIMARY KEY,
    name      VARCHAR(50) NOT NULL UNIQUE,
    parent_id BIGINT REFERENCES category(id) ON DELETE SET NULL,
    CONSTRAINT category_name_min CHECK (char_length(name) >= 1)
);

CREATE TABLE brand (
    id   BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    CONSTRAINT brand_name_min CHECK (char_length(name) >= 1)
);

CREATE TABLE product (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(50) NOT NULL,
    model       TEXT,
    description TEXT,
    price       NUMERIC(7,2) NOT NULL CHECK (price >= 0),
    stock       INTEGER NOT NULL DEFAULT 0 CHECK (stock >= 0),
    specs       JSONB NOT NULL DEFAULT '{}',
    brand_id    BIGINT NOT NULL REFERENCES brand(id),
    category_id BIGINT NOT NULL REFERENCES category(id),
    active      BOOLEAN NOT NULL DEFAULT TRUE,   -- instead of DELETE: hide the product
    created_at  TIMESTAMP NOT NULL DEFAULT now(),
    CONSTRAINT product_name_min  CHECK (char_length(name) >= 1),
    CONSTRAINT product_model_len CHECK (char_length(model) <= 50)
);
CREATE INDEX idx_product_category ON product(category_id);
CREATE INDEX idx_product_brand    ON product(brand_id);

CREATE TABLE product_image (
    id         BIGSERIAL PRIMARY KEY,
    product_id BIGINT NOT NULL REFERENCES product(id) ON DELETE CASCADE,
    path       TEXT NOT NULL,
    sort_order SMALLINT NOT NULL DEFAULT 0,
    CONSTRAINT product_image_path_len CHECK (char_length(path) BETWEEN 1 AND 255)
);
CREATE INDEX idx_product_image_product ON product_image(product_id);

CREATE TABLE users (
    id            BIGSERIAL PRIMARY KEY,
    first_name    VARCHAR(50) NOT NULL,
    last_name     VARCHAR(60),
    email         VARCHAR(255) NOT NULL UNIQUE,
    password_hash TEXT NOT NULL,                      -- length depends on the hash algorithm
    role          TEXT NOT NULL DEFAULT 'USER' CHECK (role IN ('USER', 'ADMIN')),
    phone         VARCHAR(20),
    active        BOOLEAN NOT NULL DEFAULT TRUE,   -- instead of DELETE: hide user
    birth_date    DATE NOT NULL,
    CONSTRAINT users_first_name_min CHECK (char_length(first_name) >= 1),
    CONSTRAINT users_email_min      CHECK (char_length(email) >= 3)
);

CREATE TABLE review (
    id           BIGSERIAL PRIMARY KEY,
    product_id   BIGINT NOT NULL REFERENCES product(id) ON DELETE CASCADE,
    user_id      BIGINT NOT NULL REFERENCES users(id),
    parent_id    BIGINT REFERENCES review(id) ON DELETE CASCADE,  -- answer to another review
    text         TEXT NOT NULL,
    rating       SMALLINT CHECK (rating BETWEEN 1 AND 5),         -- NULL for answers
    published_at TIMESTAMP NOT NULL DEFAULT now()
);
CREATE INDEX idx_review_product ON review(product_id);

CREATE TABLE cart (
    id      BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE cart_item (
    id         BIGSERIAL PRIMARY KEY,
    cart_id    BIGINT NOT NULL REFERENCES cart(id) ON DELETE CASCADE,
    product_id BIGINT NOT NULL REFERENCES product(id),
    quantity   SMALLINT NOT NULL CHECK (quantity > 0),
    UNIQUE (cart_id, product_id)
);

CREATE TABLE address (
    id           BIGSERIAL PRIMARY KEY,
    user_id      BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    street       TEXT NOT NULL,
    house_number TEXT NOT NULL,                       -- text: "12/A", "1234/5"
    city         TEXT NOT NULL,
    postal_code  TEXT NOT NULL,                       -- text: leading zeros, spaces ("040 01")
    country_code TEXT NOT NULL CHECK (country_code ~ '^[A-Z]{2}$'),   -- ISO: SK, CZ, UA
    -- Rows used by orders are never edited: a change = new row + old one active = FALSE
    active       BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT address_street_len CHECK (char_length(street)       BETWEEN 1 AND 100),
    CONSTRAINT address_house_len  CHECK (char_length(house_number) BETWEEN 1 AND 20),
    CONSTRAINT address_city_len   CHECK (char_length(city)         BETWEEN 1 AND 100),
    CONSTRAINT address_psc_len    CHECK (char_length(postal_code)  BETWEEN 1 AND 12)
);
CREATE INDEX idx_address_user ON address(user_id);

CREATE TABLE orders (
    id         BIGSERIAL PRIMARY KEY,
    user_id    BIGINT NOT NULL REFERENCES users(id),
    address_id BIGINT NOT NULL REFERENCES address(id),
    status     VARCHAR(25) NOT NULL DEFAULT 'NEW'
               CHECK (status IN ('NEW', 'PAID', 'SHIPPED', 'DONE', 'CANCELLED')),
    total      NUMERIC(10,2) NOT NULL CHECK (total >= 0),
    created_at TIMESTAMP NOT NULL DEFAULT now()
);
CREATE INDEX idx_orders_user ON orders(user_id);

CREATE TABLE order_item (
    order_id     BIGINT NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    product_id   BIGINT NOT NULL REFERENCES product(id),
    product_name TEXT NOT NULL,                       -- name at the time of purchase
    quantity     SMALLINT NOT NULL CHECK (quantity > 0),
    price        NUMERIC(7,2) NOT NULL CHECK (price >= 0),  -- price at the time of purchase
    PRIMARY KEY (order_id, product_id),               -- one row per product in an order; also indexes order_id
    CONSTRAINT order_item_name_len CHECK (char_length(product_name) BETWEEN 1 AND 100)
);
