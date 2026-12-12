package org.example.orders.order;

import org.example.rest.RestClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RestOrderDaoTest {

    private RestClient restClient;
    private RestOrderDao orderDao;

    private final Order order = new Order(
            1L,
            10L,
            20L,
            Order.OrderStatus.NEW,
            new BigDecimal("150.50"),
            Instant.parse("2026-01-01T10:00:00Z")
    );

    @BeforeEach
    void setUp() {
        restClient = mock(RestClient.class);
        orderDao = new RestOrderDao(restClient);
    }

    @Test
    void createShouldNotBeSupported() {
        assertThrows(UnsupportedOperationException.class, () -> orderDao.create(order));
        verifyNoInteractions(restClient);
    }

    @Test
    void findByIdShouldSendGetRequest() {
        when(restClient.get("/orders/1", Order.class)).thenReturn(order);
        Order result = orderDao.findById(1L);

        assertEquals(order, result);
        verify(restClient).get("/orders/1", Order.class);
    }

    @Test
    void findByUserIdShouldSendGetListRequest() {
        when(restClient.getList("/orders/user/10", Order.class)).thenReturn(List.of(order));
        List<Order> result = orderDao.findByUserId(10L);

        assertEquals(List.of(order), result);
        verify(restClient).getList("/orders/user/10", Order.class);
    }

    @Test
    void findByStatusShouldSendGetListRequest() {
        when(restClient.getList("/orders/status/NEW", Order.class)).thenReturn(List.of(order));
        List<Order> result = orderDao.findByStatus(Order.OrderStatus.NEW);

        assertEquals(List.of(order), result);
        verify(restClient).getList("/orders/status/NEW", Order.class);
    }

    @Test
    void findAllShouldSendGetListRequest() {
        when(restClient.getList("/orders", Order.class)).thenReturn(List.of(order));
        List<Order> result = orderDao.findAll();

        assertEquals(List.of(order), result);
        verify(restClient).getList("/orders", Order.class);
    }

    @Test
    void updateShouldNotBeSupported() {
        assertThrows(UnsupportedOperationException.class, () -> orderDao.update(order));
        verifyNoInteractions(restClient);
    }

    @Test
    void findByIdShouldReturnResultFromRestClient() {
        Order anotherOrder = order.withId(2L);

        when(restClient.get("/orders/2", Order.class)).thenReturn(anotherOrder);
        assertEquals(anotherOrder, orderDao.findById(2L));
    }

    @Test
    void findByUserIdShouldReturnEmptyListWhenNoOrdersExist() {
        when(restClient.getList("/orders/user/99", Order.class)).thenReturn(List.of());
        assertTrue(orderDao.findByUserId(99L).isEmpty());
    }

    @Test
    void findByStatusShouldReturnEmptyListWhenNoOrdersMatch() {
        when(restClient.getList("/orders/status/CANCELLED", Order.class)).thenReturn(List.of());
        assertTrue(orderDao.findByStatus(Order.OrderStatus.CANCELLED).isEmpty());
    }
}
