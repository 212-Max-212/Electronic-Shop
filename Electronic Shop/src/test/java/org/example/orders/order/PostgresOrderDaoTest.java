package org.example.orders.order;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
class PostgresOrderDaoTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    private JdbcTemplate jdbcTemplate;
    private PostgresOrderDao orderDao;

    private final Instant firstDate = Instant.parse("2026-01-01T10:00:00Z");
    private final Instant secondDate = Instant.parse("2026-01-02T10:00:00Z");

    @BeforeEach
    void setUp() {
        DataSource dataSource = new DriverManagerDataSource(
                postgres.getJdbcUrl(),
                postgres.getUsername(),
                postgres.getPassword()
        );

        jdbcTemplate = new JdbcTemplate(dataSource);
        orderDao = new PostgresOrderDao(jdbcTemplate);

        jdbcTemplate.execute("DROP TABLE IF EXISTS orders");
        jdbcTemplate.execute("DROP TABLE IF EXISTS status");

        jdbcTemplate.execute("""
                CREATE TABLE status (
                    id BIGSERIAL PRIMARY KEY,
                    status VARCHAR(20) NOT NULL UNIQUE
                )
                """);

        jdbcTemplate.execute("""
                CREATE TABLE orders (
                    id BIGSERIAL PRIMARY KEY,
                    user_id BIGINT NOT NULL,
                    address_id BIGINT NOT NULL,
                    status_id BIGINT NOT NULL REFERENCES status(id),
                    total NUMERIC(12, 2) NOT NULL,
                    created_at TIMESTAMP
                )
                """);

        jdbcTemplate.update("""
                INSERT INTO status (status)
                VALUES ('NEW'), ('PAID'), ('SHIPPED'), ('DONE'), ('CANCELLED')
                """);
    }

    private Order createOrder(
            Long userId,
            Long addressId,
            Order.OrderStatus status,
            String total,
            Instant createdAt
    ) {
        return orderDao.create(new Order(
                null,
                userId,
                addressId,
                status,
                new BigDecimal(total),
                createdAt
        ));
    }

    @Test
    void createShouldSaveOrder() {
        Order created = createOrder(1L, 10L, Order.OrderStatus.NEW, "150.50", firstDate);

        assertNotNull(created.id());
        assertEquals(1L, created.userId());
        assertEquals(10L, created.addressId());
        assertEquals(Order.OrderStatus.NEW, created.status());
        assertEquals(new BigDecimal("150.50"), created.totalPrice());
        assertEquals(firstDate, created.createdAt());
    }

    @Test
    void createShouldSetCreatedAtWhenItIsNull() {
        Order created = createOrder(1L, 10L, Order.OrderStatus.NEW, "100.00", null);

        assertNotNull(created.id());
        assertNotNull(created.createdAt());
    }

    @Test
    void createShouldRejectUnknownStatus() {
        jdbcTemplate.update("DELETE FROM status WHERE status = 'NEW'");

        Order order = new Order(
                null,
                1L,
                10L,
                Order.OrderStatus.NEW,
                new BigDecimal("100.00"),
                firstDate
        );

        assertThrows(IllegalArgumentException.class, () -> orderDao.create(order));
    }

    @Test
    void findByIdShouldReturnOrder() {
        Order created = createOrder(1L, 10L, Order.OrderStatus.PAID, "250.00", firstDate);
        Order found = orderDao.findById(created.id());

        assertEquals(created, found);
    }

    @Test
    void findByIdShouldThrowWhenOrderDoesNotExist() {
        assertThrows(NoSuchElementException.class, () -> orderDao.findById(999L));
    }

    @Test
    void findByUserIdShouldReturnOnlyUsersOrders() {
        createOrder(1L, 10L, Order.OrderStatus.NEW, "100.00", firstDate);
        createOrder(2L, 20L, Order.OrderStatus.PAID, "200.00", secondDate);
        createOrder(1L, 10L, Order.OrderStatus.DONE, "300.00", secondDate);

        List<Order> orders = orderDao.findByUserId(1L);

        assertEquals(2, orders.size());
        assertTrue(orders.stream().allMatch(o -> o.userId().equals(1L)));
        assertEquals(Order.OrderStatus.DONE, orders.get(0).status());
        assertEquals(Order.OrderStatus.NEW, orders.get(1).status());
    }

    @Test
    void findByUserIdShouldReturnEmptyListWhenUserHasNoOrders() {
        assertTrue(orderDao.findByUserId(999L).isEmpty());
    }

    @Test
    void findByStatusShouldReturnOnlyOrdersWithRequestedStatus() {
        createOrder(1L, 10L, Order.OrderStatus.NEW, "100.00", firstDate);
        createOrder(2L, 20L, Order.OrderStatus.PAID, "200.00", secondDate);
        createOrder(3L, 30L, Order.OrderStatus.NEW, "300.00", secondDate);

        List<Order> orders = orderDao.findByStatus(Order.OrderStatus.NEW);

        assertEquals(2, orders.size());
        assertTrue(orders.stream().allMatch(o -> o.status() == Order.OrderStatus.NEW));
        assertEquals(new BigDecimal("300.00"), orders.get(0).totalPrice());
    }

    @Test
    void findByStatusShouldReturnEmptyListWhenNoOrdersMatch() {
        assertTrue(orderDao.findByStatus(Order.OrderStatus.CANCELLED).isEmpty());
    }

    @Test
    void findAllShouldReturnAllOrders() {
        createOrder(1L, 10L, Order.OrderStatus.NEW, "100.00", firstDate);
        createOrder(2L, 20L, Order.OrderStatus.PAID, "200.00", secondDate);

        List<Order> orders = orderDao.findAll();

        assertEquals(2, orders.size());
        assertEquals(Order.OrderStatus.PAID, orders.get(0).status());
        assertEquals(Order.OrderStatus.NEW, orders.get(1).status());
    }

    @Test
    void findAllShouldReturnEmptyListWhenNoOrdersExist() {
        assertTrue(orderDao.findAll().isEmpty());
    }

    @Test
    void findByStatusShouldSortOrdersByDateDescending() {
        createOrder(1L, 10L, Order.OrderStatus.NEW, "100.00", firstDate);
        createOrder(2L, 20L, Order.OrderStatus.NEW, "200.00", secondDate);

        List<Order> orders = orderDao.findByStatus(Order.OrderStatus.NEW);

        assertEquals(firstDate, orders.get(1).createdAt());
        assertEquals(secondDate, orders.get(0).createdAt());
    }

    @Test
    void updateShouldModifyOrder() {
        Order created = createOrder(1L, 10L, Order.OrderStatus.NEW, "100.00", firstDate);

        Order updated = new Order(
                created.id(),
                2L,
                20L,
                Order.OrderStatus.PAID,
                new BigDecimal("250.00"),
                secondDate
        );

        orderDao.update(updated);
        Order found = orderDao.findById(created.id());

        assertEquals(20L, found.addressId());
        assertEquals(Order.OrderStatus.PAID, found.status());
        assertEquals(new BigDecimal("250.00"), found.totalPrice());

        assertEquals(1L, found.userId());
        assertEquals(firstDate, found.createdAt());
    }

    @Test
    void updateShouldThrowWhenOrderDoesNotExist() {
        Order order = new Order(
                999L,
                1L,
                10L,
                Order.OrderStatus.NEW,
                new BigDecimal("100.00"),
                firstDate
        );

        assertThrows(NoSuchElementException.class, () -> orderDao.update(order));
    }

    @Test
    void updateShouldRejectUnknownStatus() {
        Order created = createOrder(1L, 10L, Order.OrderStatus.NEW, "100.00", firstDate);

        jdbcTemplate.update("DELETE FROM status WHERE status = 'PAID'");
        Order updated = created.withStatus(Order.OrderStatus.PAID);

        assertThrows(IllegalArgumentException.class, () -> orderDao.update(updated));
    }
}
