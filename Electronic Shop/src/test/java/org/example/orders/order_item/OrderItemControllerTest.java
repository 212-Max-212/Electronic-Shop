package org.example.orders.order_item;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class OrderItemControllerTest {

    private OrderItemDao orderItemDao;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        orderItemDao = mock(OrderItemDao.class);

        mockMvc = MockMvcBuilders
                .standaloneSetup(new OrderItemController(orderItemDao), new OrderItemProductController(orderItemDao))
                .build();
    }

    private OrderItem createItem() {
        return new OrderItem(
                1L,
                10L,
                "Phone",
                2,
                new BigDecimal("499.99")
        );
    }

    @Test
    void findByOrderIdAndProductIdShouldReturnItem() throws Exception {
        OrderItem item = createItem();
        when(orderItemDao.findByOrderIdAndProductId(1L, 10L)).thenReturn(item);

        mockMvc.perform(get("/orders/1/items/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId", is(1)))
                .andExpect(jsonPath("$.productId", is(10)))
                .andExpect(jsonPath("$.productName", is("Phone")))
                .andExpect(jsonPath("$.quantity", is(2)))
                .andExpect(jsonPath("$.price", is(499.99)));

        verify(orderItemDao).findByOrderIdAndProductId(1L, 10L);
    }

    @Test
    void findByOrderIdAndProductIdShouldReturnNotFoundWhenMissing() throws Exception {
        when(orderItemDao.findByOrderIdAndProductId(1L, 10L)).thenThrow(new NoSuchElementException("Order item not found"));

        mockMvc.perform(get("/orders/1/items/10")).andExpect(status().isNotFound());
        verify(orderItemDao).findByOrderIdAndProductId(1L, 10L);
    }

    @Test
    void findByOrderIdShouldReturnItems() throws Exception {
        List<OrderItem> items = List.of(
                createItem(),
                new OrderItem(1L, 20L, "Laptop", 1, new BigDecimal("999.99"))
        );

        when(orderItemDao.findByOrderId(1L)).thenReturn(items);

        mockMvc.perform(get("/orders/1/items"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].productId", is(10)))
                .andExpect(jsonPath("$[1].productId", is(20)));

        verify(orderItemDao).findByOrderId(1L);
    }

    @Test
    void findByOrderIdShouldReturnEmptyList() throws Exception {
        when(orderItemDao.findByOrderId(1L)).thenReturn(List.of());

        mockMvc.perform(get("/orders/1/items"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(orderItemDao).findByOrderId(1L);
    }

    @Test
    void findByProductIdShouldReturnItems() throws Exception {
        List<OrderItem> items = List.of(
                createItem(),
                new OrderItem(2L, 10L, "Phone", 1, new BigDecimal("450.00"))
        );

        when(orderItemDao.findByProductId(10L)).thenReturn(items);

        mockMvc.perform(get("/order-items/product/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].orderId", is(1)))
                .andExpect(jsonPath("$[1].orderId", is(2)));

        verify(orderItemDao).findByProductId(10L);
    }

    @Test
    void findByProductIdShouldReturnEmptyList() throws Exception {
        when(orderItemDao.findByProductId(10L)).thenReturn(List.of());

        mockMvc.perform(get("/order-items/product/10"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(orderItemDao).findByProductId(10L);
    }
}
