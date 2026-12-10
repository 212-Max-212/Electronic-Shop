package org.example.outdated;

import org.example.orders.order_item.OrderItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class MemoryOrderItemDaoTest {

    private MemoryOrderItemDao dao;

    @BeforeEach
    void setUp() {
        dao = new MemoryOrderItemDao();
    }

    private OrderItem createOrderItem(Long orderId, Long productId, String productName, String price, int quantity) {
        return new OrderItem(null, orderId, productId, productName, new BigDecimal(price), quantity);
    }

    private OrderItem addOrderItem(Long orderId, Long productId, String productName, String price, int quantity) {
        return dao.create(createOrderItem(orderId, productId, productName, price, quantity));
    }

    // create

    @Test
    void createAssignsId() {
        OrderItem created = addOrderItem(1L, 10L, "Phone", "500.00", 2);
        assertEquals(1L, created.id());
    }

    @Test
    void createIncrementsId() {
        OrderItem first = addOrderItem(1L, 10L, "Phone", "500.00", 2);
        OrderItem second = addOrderItem(1L, 20L, "Laptop", "1000.00", 1);

        assertEquals(1L, first.id());
        assertEquals(2L, second.id());
    }

    @Test
    void createRejectsOrderItemWithExistingId() {
        OrderItem item = createOrderItem(
                1L,
                10L,
                "Phone",
                "500.00",
                2
        ).withId(10L);
        assertThrows(IllegalArgumentException.class, () -> dao.create(item));
    }

    // findById

    @Test
    void findByIdReturnsOrderItem() {
        OrderItem created = addOrderItem(1L, 10L, "Phone", "500.00", 2);
        assertEquals(created, dao.findById(created.id()));
    }

    @Test
    void findByIdThrowsWhenOrderItemDoesNotExist() {
        assertThrows(NoSuchElementException.class, () -> dao.findById(100L));
    }

    @Test
    void findByIdThrowsWhenIdIsNull() {
        assertThrows(NoSuchElementException.class, () -> dao.findById(null));
    }

    // findByOrderId

    @Test
    void findByOrderIdReturnsMatchingItems() {
        addOrderItem(1L, 10L, "Phone", "500.00", 2);
        addOrderItem(1L, 20L, "Laptop", "1000.00", 1);
        addOrderItem(2L, 30L, "Tablet", "300.00", 1);

        assertEquals(2, dao.findByOrderId(1L).size());
    }

    @Test
    void findByOrderIdReturnsEmptyListWhenThereAreNoMatches() {
        addOrderItem(1L, 10L, "Phone", "500.00", 2);
        assertTrue(dao.findByOrderId(2L).isEmpty());
    }

    // findByProductId

    @Test
    void findByProductIdReturnsMatchingItems() {
        addOrderItem(1L, 10L, "Phone", "500.00", 2);
        addOrderItem(2L, 10L, "Phone", "500.00", 1);
        addOrderItem(3L, 20L, "Laptop", "1000.00", 1);

        assertEquals(2, dao.findByProductId(10L).size());
    }

    @Test
    void findByProductIdReturnsEmptyListWhenThereAreNoMatches() {
        addOrderItem(1L, 10L, "Phone", "500.00", 2);
        assertTrue(dao.findByProductId(20L).isEmpty());
    }

    // update

    @Test
    void updateReplacesOrderItem() {
        OrderItem created = addOrderItem(1L, 10L, "Phone", "500.00", 2);
        OrderItem updated = created.withQuantity(5);

        dao.update(updated);
        assertEquals(updated, dao.findById(created.id()));
    }

    @Test
    void updateThrowsWhenOrderItemDoesNotExist() {
        OrderItem item = createOrderItem(
                1L,
                10L,
                "Phone",
                "500.00",
                2
        ).withId(100L);
        assertThrows(NoSuchElementException.class, () -> dao.update(item));
    }

    @Test
    void updateThrowsWhenIdIsNull() {
        OrderItem item = createOrderItem(1L, 10L, "Phone", "500.00", 2);
        assertThrows(NoSuchElementException.class, () -> dao.update(item));
    }

    // delete

    @Test
    void deleteRemovesOrderItem() {
        OrderItem created = addOrderItem(1L, 10L, "Phone", "500.00", 2);
        dao.delete(created.id());

        assertThrows(NoSuchElementException.class, () -> dao.findById(created.id()));
    }

    @Test
    void deleteThrowsWhenOrderItemDoesNotExist() {
        assertThrows(NoSuchElementException.class, () -> dao.delete(100L));
    }

    @Test
    void deleteThrowsWhenIdIsNull() {
        assertThrows(NoSuchElementException.class, () -> dao.delete(null));
    }

    // deleteByOrderId

    @Test
    void deleteByOrderIdRemovesAllItemsOfOrder() {
        addOrderItem(1L, 10L, "Phone", "500.00", 2);
        addOrderItem(1L, 20L, "Laptop", "1000.00", 1);
        addOrderItem(2L, 30L, "Tablet", "300.00", 1);

        dao.deleteByOrderId(1L);

        assertTrue(dao.findByOrderId(1L).isEmpty());
        assertEquals(1, dao.findByOrderId(2L).size());
    }

    @Test
    void deleteByOrderIdDoesNothingWhenOrderHasNoItems() {
        addOrderItem(1L, 10L, "Phone", "500.00", 2);

        assertDoesNotThrow(() -> dao.deleteByOrderId(2L));
        assertEquals(1, dao.findByOrderId(1L).size());
    }
}
