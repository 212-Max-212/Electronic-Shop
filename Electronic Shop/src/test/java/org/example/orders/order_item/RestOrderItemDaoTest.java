package org.example.orders.order_item;

import org.example.rest.RestClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RestOrderItemDaoTest {

    private RestClient restClient;
    private RestOrderItemDao dao;

    private final OrderItem item = new OrderItem(
            1L,
            10L,
            "Phone",
            2,
            new BigDecimal("499.99")
    );

    @BeforeEach
    void setUp() {
        restClient = mock(RestClient.class);
        dao = new RestOrderItemDao(restClient);
    }

    @Test
    void createShouldThrowUnsupportedOperationException() {
        assertThrows(UnsupportedOperationException.class, () -> dao.create(item));
        verifyNoInteractions(restClient);
    }

    @Test
    void findByOrderIdAndProductIdShouldReturnItem() {
        when(restClient.get("/orders/1/items/10", OrderItem.class)).thenReturn(item);
        OrderItem result = dao.findByOrderIdAndProductId(1L, 10L);

        assertEquals(item, result);
        verify(restClient).get("/orders/1/items/10", OrderItem.class);
    }

    @Test
    void findByOrderIdShouldReturnItems() {
        List<OrderItem> items = List.of(
                item,
                new OrderItem(1L, 20L, "Laptop", 1, new BigDecimal("999.99"))
        );

        when(restClient.getList("/orders/1/items", OrderItem.class)).thenReturn(items);
        List<OrderItem> result = dao.findByOrderId(1L);

        assertEquals(items, result);
        verify(restClient).getList("/orders/1/items", OrderItem.class);
    }

    @Test
    void findByProductIdShouldReturnItems() {
        when(restClient.getList("/order-items/product/10", OrderItem.class)).thenReturn(List.of(item));

        assertEquals(List.of(item), dao.findByProductId(10L));
        verify(restClient).getList("/order-items/product/10", OrderItem.class);
    }

    @Test
    void updateShouldThrowUnsupportedOperationException() {
        assertThrows(UnsupportedOperationException.class, () -> dao.update(item));
        verifyNoInteractions(restClient);
    }

    @Test
    void deleteShouldThrowUnsupportedOperationException() {
        assertThrows(UnsupportedOperationException.class, () -> dao.delete(1L, 10L));
        verifyNoInteractions(restClient);
    }

    @Test
    void deleteByOrderIdShouldThrowUnsupportedOperationException() {
        assertThrows(UnsupportedOperationException.class, () -> dao.deleteByOrderId(1L));
        verifyNoInteractions(restClient);
    }

    @Test
    void findByOrderIdAndProductIdShouldPropagateRestClientException() {
        RuntimeException exception = new RuntimeException("Connection failed");
        when(restClient.get("/orders/1/items/10", OrderItem.class)).thenThrow(exception);

        RuntimeException result = assertThrows(RuntimeException.class, () -> dao.findByOrderIdAndProductId(1L, 10L));
        assertSame(exception, result);
    }

    @Test
    void findByOrderIdShouldPropagateRestClientException() {
        RuntimeException exception = new RuntimeException("Connection failed");
        when(restClient.getList("/orders/1/items", OrderItem.class)).thenThrow(exception);

        RuntimeException result = assertThrows(RuntimeException.class, () -> dao.findByOrderId(1L));
        assertSame(exception, result);
    }
}
