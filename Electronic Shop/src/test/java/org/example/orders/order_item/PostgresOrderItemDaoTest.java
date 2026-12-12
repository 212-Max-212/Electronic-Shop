package org.example.orders.order_item;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
class PostgresOrderItemDaoTest {

    @Container
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    private PostgresOrderItemDao dao;

    @BeforeEach
    void setUp() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setDriverClassName("org.postgresql.Driver");
        dataSource.setUrl(postgres.getJdbcUrl());
        dataSource.setUsername(postgres.getUsername());
        dataSource.setPassword(postgres.getPassword());

        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        jdbcTemplate.execute("DROP TABLE IF EXISTS order_item");
        jdbcTemplate.execute("""
                CREATE TABLE order_item (
                    order_id BIGINT NOT NULL,
                    product_id BIGINT NOT NULL,
                    product_name VARCHAR(255) NOT NULL,
                    quantity SMALLINT NOT NULL,
                    price NUMERIC(12, 2) NOT NULL,
                    PRIMARY KEY (order_id, product_id)
                )
                """);

        dao = new PostgresOrderItemDao(jdbcTemplate);
    }

    private OrderItem createItem(
            Long orderId,
            Long productId,
            String name,
            int quantity,
            String price
    ) {
        return new OrderItem(
                orderId,
                productId,
                name,
                quantity,
                new BigDecimal(price)
        );
    }

    @Test
    void createShouldSaveItem() {
        OrderItem item = createItem(1L, 10L, "Phone", 2, "499.99");
        OrderItem result = dao.create(item);

        assertEquals(item, result);
        assertEquals(item, dao.findByOrderIdAndProductId(1L, 10L));
    }

    @Test
    void createShouldRejectNullItem() {
        assertThrows(IllegalArgumentException.class, () -> dao.create(null));
    }

    @Test
    void createShouldRejectZeroQuantity() {
        OrderItem item = createItem(1L, 10L, "Phone", 0, "499.99");
        assertThrows(IllegalArgumentException.class, () -> dao.create(item));
    }

    @Test
    void createShouldRejectNegativeQuantity() {
        OrderItem item = createItem(1L, 10L, "Phone", -1, "499.99");
        assertThrows(IllegalArgumentException.class, () -> dao.create(item));
    }

    @Test
    void createShouldRejectQuantityAboveMaximum() {
        OrderItem item = createItem(1L, 10L, "Phone", Short.MAX_VALUE + 1, "499.99");
        assertThrows(IllegalArgumentException.class, () -> dao.create(item));
    }

    @Test
    void createShouldRejectNullPrice() {
        OrderItem item = new OrderItem(1L, 10L, "Phone", 1, null);
        assertThrows(IllegalArgumentException.class, () -> dao.create(item));
    }

    @Test
    void createShouldRejectNegativePrice() {
        OrderItem item = createItem(1L, 10L, "Phone", 1, "-1.00");
        assertThrows(IllegalArgumentException.class, () -> dao.create(item));
    }

    @Test
    void findByOrderIdAndProductIdShouldReturnItem() {
        OrderItem item = createItem(1L, 10L, "Phone", 2, "499.99");
        dao.create(item);

        OrderItem result = dao.findByOrderIdAndProductId(1L, 10L);
        assertEquals(item, result);
    }

    @Test
    void findByOrderIdAndProductIdShouldThrowWhenMissing() {
        assertThrows(NoSuchElementException.class, () -> dao.findByOrderIdAndProductId(1L, 10L));
    }

    @Test
    void findByOrderIdShouldReturnAllOrderItems() {
        OrderItem first = createItem(1L, 10L, "Phone", 1, "499.99");
        OrderItem second = createItem(1L, 20L, "Laptop", 2, "999.99");

        dao.create(first);
        dao.create(second);

        List<OrderItem> result = dao.findByOrderId(1L);

        assertEquals(2, result.size());
        assertEquals(List.of("Laptop", "Phone"), result.stream().map(OrderItem::productName).toList());
    }

    @Test
    void findByOrderIdShouldReturnEmptyListWhenNoItems() {
        assertTrue(dao.findByOrderId(1L).isEmpty());
    }

    @Test
    void findByProductIdShouldReturnAllMatchingItems() {
        OrderItem first = createItem(1L, 10L, "Phone", 1, "499.99");
        OrderItem second = createItem(2L, 10L, "Phone", 2, "450.00");

        dao.create(first);
        dao.create(second);
        dao.create(createItem(3L, 20L, "Laptop", 1, "999.99"));

        List<OrderItem> result = dao.findByProductId(10L);

        assertEquals(2, result.size());
        assertEquals(List.of(1L, 2L), result.stream().map(OrderItem::orderId).toList());
    }

    @Test
    void findByProductIdShouldReturnEmptyListWhenNoItems() {
        assertTrue(dao.findByProductId(10L).isEmpty());
    }

    @Test
    void updateShouldModifyExistingItem() {
        dao.create(createItem(1L, 10L, "Phone", 1, "499.99"));
        OrderItem updated = createItem(1L, 10L, "New Phone", 3, "599.99");

        dao.update(updated);
        assertEquals(updated, dao.findByOrderIdAndProductId(1L, 10L));
    }

    @Test
    void updateShouldRejectNullItem() {
        assertThrows(IllegalArgumentException.class, () -> dao.update(null));
    }

    @Test
    void updateShouldRejectInvalidQuantity() {
        OrderItem item = createItem(1L, 10L, "Phone", 0, "499.99");
        assertThrows(IllegalArgumentException.class, () -> dao.update(item));
    }

    @Test
    void updateShouldRejectInvalidPrice() {
        OrderItem item = createItem(1L, 10L, "Phone", 1, "-1.00");
        assertThrows(IllegalArgumentException.class, () -> dao.update(item));
    }

    @Test
    void updateShouldThrowWhenItemDoesNotExist() {
        OrderItem item = createItem(1L, 10L, "Phone", 1, "499.99");
        assertThrows(NoSuchElementException.class, () -> dao.update(item));
    }

    @Test
    void deleteShouldRemoveItem() {
        dao.create(createItem(1L, 10L, "Phone", 1, "499.99"));
        dao.delete(1L, 10L);

        assertTrue(dao.findByOrderId(1L).isEmpty());
    }

    @Test
    void deleteShouldThrowWhenItemDoesNotExist() {
        assertThrows(NoSuchElementException.class, () -> dao.delete(1L, 10L));
    }

    @Test
    void deleteByOrderIdShouldRemoveAllOrderItems() {
        dao.create(createItem(1L, 10L, "Phone", 1, "499.99"));
        dao.create(createItem(1L, 20L, "Laptop", 1, "999.99"));
        dao.create(createItem(2L, 10L, "Phone", 1, "499.99"));

        dao.deleteByOrderId(1L);

        assertTrue(dao.findByOrderId(1L).isEmpty());
        assertEquals(1, dao.findByOrderId(2L).size());
    }

    @Test
    void deleteByOrderIdShouldNotFailWhenOrderHasNoItems() {
        assertDoesNotThrow(() -> dao.deleteByOrderId(1L));
    }
}
