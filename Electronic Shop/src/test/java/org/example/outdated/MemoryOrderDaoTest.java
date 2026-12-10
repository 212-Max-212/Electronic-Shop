package org.example.outdated;

import org.example.orders.order.Order;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class MemoryOrderDaoTest {

    private MemoryOrderDao dao;

    private final Instant createdAt = Instant.parse("2026-01-01T10:00:00Z");

    @BeforeEach
    void setUp() {
        dao = new MemoryOrderDao();
    }

    private Order createOrder(Long userId, Long addressId, Order.OrderStatus status, String totalPrice) {
        return new Order(null, userId, addressId, status, new BigDecimal(totalPrice), createdAt);
    }

    private Order addOrder(Long userId, Long addressId, Order.OrderStatus status, String totalPrice) {
        return dao.create(createOrder(userId, addressId, status, totalPrice));
    }

    // create

    @Test
    void createAssignsId() {
        Order created = addOrder(1L, 10L, Order.OrderStatus.NEW, "100.00");
        assertEquals(1L, created.id());
    }

    @Test
    void createIncrementsId() {
        Order first = addOrder(1L, 10L, Order.OrderStatus.NEW, "100.00");
        Order second = addOrder(2L, 20L, Order.OrderStatus.PAID, "200.00");

        assertEquals(1L, first.id());
        assertEquals(2L, second.id());
    }

    @Test
    void createPreservesOrderData() {
        Order created = addOrder(1L, 10L, Order.OrderStatus.NEW, "100.00");

        assertEquals(1L, created.userId());
        assertEquals(10L, created.addressId());
        assertEquals(Order.OrderStatus.NEW, created.status());
        assertEquals(new BigDecimal("100.00"), created.totalPrice());
        assertEquals(createdAt, created.createdAt());
    }

    @Test
    void createRejectsOrderWithExistingId() {
        Order order = createOrder(1L, 10L, Order.OrderStatus.NEW, "100.00").withId(10L);
        assertThrows(IllegalArgumentException.class, () -> dao.create(order));
    }

    // findById

    @Test
    void findByIdReturnsOrder() {
        Order created = addOrder(1L, 10L, Order.OrderStatus.NEW, "100.00");
        assertEquals(created, dao.findById(created.id()));
    }

    @Test
    void findByIdThrowsWhenOrderDoesNotExist() {
        assertThrows(NoSuchElementException.class, () -> dao.findById(100L));
    }

    @Test
    void findByIdThrowsWhenIdIsNull() {
        assertThrows(NoSuchElementException.class, () -> dao.findById(null));
    }

    // findByUserId

    @Test
    void findByUserIdReturnsMatchingOrders() {
        addOrder(1L, 10L, Order.OrderStatus.NEW, "100.00");
        addOrder(1L, 11L, Order.OrderStatus.PAID, "200.00");
        addOrder(2L, 20L, Order.OrderStatus.NEW, "300.00");

        assertEquals(2, dao.findByUserId(1L).size());
    }

    @Test
    void findByUserIdReturnsEmptyListWhenThereAreNoMatches() {
        addOrder(1L, 10L, Order.OrderStatus.NEW, "100.00");
        assertTrue(dao.findByUserId(2L).isEmpty());
    }

    // findByStatus

    @Test
    void findByStatusReturnsMatchingOrders() {
        addOrder(1L, 10L, Order.OrderStatus.NEW, "100.00");
        addOrder(2L, 20L, Order.OrderStatus.NEW, "200.00");
        addOrder(3L, 30L, Order.OrderStatus.PAID, "300.00");

        assertEquals(2, dao.findByStatus(Order.OrderStatus.NEW).size());
    }

    @Test
    void findByStatusReturnsEmptyListWhenThereAreNoMatches() {
        addOrder(1L, 10L, Order.OrderStatus.NEW, "100.00");
        assertTrue(dao.findByStatus(Order.OrderStatus.DONE).isEmpty());
    }

    // findAll

    @Test
    void findAllReturnsAllOrders() {
        addOrder(1L, 10L, Order.OrderStatus.NEW, "100.00");
        addOrder(2L, 20L, Order.OrderStatus.PAID, "200.00");

        assertEquals(2, dao.findAll().size());
    }

    @Test
    void findAllReturnsEmptyListWhenThereAreNoOrders() {
        assertTrue(dao.findAll().isEmpty());
    }

    @Test
    void findAllReturnsUnmodifiableList() {
        addOrder(1L, 10L, Order.OrderStatus.NEW, "100.00");
        assertThrows(UnsupportedOperationException.class, () -> dao.findAll().clear());
    }

    // update

    @Test
    void updateReplacesOrder() {
        Order created = addOrder(1L, 10L, Order.OrderStatus.NEW, "100.00");
        Order updated = created.withStatus(Order.OrderStatus.PAID);

        dao.update(updated);
        assertEquals(updated, dao.findById(created.id()));
    }

    @Test
    void updateThrowsWhenOrderDoesNotExist() {
        Order order = createOrder(1L, 10L, Order.OrderStatus.NEW, "100.00").withId(100L);
        assertThrows(NoSuchElementException.class, () -> dao.update(order));
    }

    @Test
    void updateThrowsWhenIdIsNull() {
        Order order = createOrder(1L, 10L, Order.OrderStatus.NEW, "100.00");
        assertThrows(NoSuchElementException.class, () -> dao.update(order));
    }

    // delete

    @Test
    void deleteChangesOrderStatusToCancelled() {
        Order created = addOrder(1L, 10L, Order.OrderStatus.NEW, "100.00");
        dao.delete(created.id());

        assertEquals(Order.OrderStatus.CANCELLED, dao.findById(created.id()).status());
    }

    @Test
    void deleteThrowsWhenOrderDoesNotExist() {
        assertThrows(NoSuchElementException.class, () -> dao.delete(100L));
    }

    @Test
    void deleteThrowsWhenIdIsNull() {
        assertThrows(NoSuchElementException.class, () -> dao.delete(null));
    }
}
