package org.example.orders.order;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.orders.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class OrderControllerTest {

    private OrderDao orderDao;
    private OrderService orderService;
    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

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
        orderDao = mock(OrderDao.class);
        orderService = mock(OrderService.class);
        objectMapper = new ObjectMapper().findAndRegisterModules();

        mockMvc = MockMvcBuilders
                .standaloneSetup(new OrderController(orderDao, orderService))
                .build();
    }

    @Test
    void checkoutShouldReturnCreatedOrder() throws Exception {
        CheckoutRequest request = new CheckoutRequest(10L, 20L, Map.of(5L, 2));
        when(orderService.placeOrder(10L, 20L, request.quantities())).thenReturn(order);

        mockMvc.perform(post("/orders/checkout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.userId").value(10))
                .andExpect(jsonPath("$.addressId").value(20))
                .andExpect(jsonPath("$.status").value("NEW"))
                .andExpect(jsonPath("$.totalPrice").value(150.50));

        verify(orderService).placeOrder(10L, 20L, request.quantities());
    }

    @Test
    void checkoutShouldReturnBadRequestWhenRequestIsInvalid() throws Exception {
        CheckoutRequest request = new CheckoutRequest(null, 20L, Map.of(5L, 1));

        when(orderService.placeOrder(isNull(), eq(20L), any()))
                .thenThrow(new IllegalArgumentException("User ID is required"));

        mockMvc.perform(post("/orders/checkout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void checkoutShouldReturnConflictWhenOrderCannotBePlaced() throws Exception {
        CheckoutRequest request = new CheckoutRequest(10L, 20L, Map.of(5L, 100));

        when(orderService.placeOrder(eq(10L), eq(20L), any()))
                .thenThrow(new IllegalStateException("Not enough stock"));

        mockMvc.perform(post("/orders/checkout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    void cancelShouldReturnCancelledOrder() throws Exception {
        Order cancelled = order.withStatus(Order.OrderStatus.CANCELLED);
        when(orderService.cancelOrder(10L, 1L)).thenReturn(cancelled);

        mockMvc.perform(post("/orders/1/cancel")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CancelOrderRequest(10L))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        verify(orderService).cancelOrder(10L, 1L);
    }

    @Test
    void cancelShouldReturnNotFoundWhenOrderDoesNotExist() throws Exception {
        when(orderService.cancelOrder(10L, 999L)).thenThrow(new NoSuchElementException("Order not found"));

        mockMvc.perform(post("/orders/999/cancel")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CancelOrderRequest(10L))))
                .andExpect(status().isNotFound());
    }

    @Test
    void cancelShouldReturnBadRequestWhenUserCannotCancelOrder() throws Exception {
        when(orderService.cancelOrder(20L, 1L))
                .thenThrow(new IllegalArgumentException("You cannot cancel another user's order"));

        mockMvc.perform(post("/orders/1/cancel")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CancelOrderRequest(20L))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void cancelShouldReturnConflictWhenOrderCannotBeCancelled() throws Exception {
        when(orderService.cancelOrder(10L, 1L))
                .thenThrow(new IllegalStateException("Only NEW orders can be cancelled"));

        mockMvc.perform(post("/orders/1/cancel")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CancelOrderRequest(10L))))
                .andExpect(status().isConflict());
    }

    @Test
    void findByIdShouldReturnOrder() throws Exception {
        when(orderDao.findById(1L)).thenReturn(order);

        mockMvc.perform(get("/orders/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("NEW"))
                .andExpect(jsonPath("$.userId").value(10));

        verify(orderDao).findById(1L);
    }

    @Test
    void findByIdShouldReturnNotFoundWhenOrderDoesNotExist() throws Exception {
        when(orderDao.findById(999L)).thenThrow(new NoSuchElementException("Order not found"));
        mockMvc.perform(get("/orders/999")).andExpect(status().isNotFound());
    }

    @Test
    void findByUserIdShouldReturnUsersOrders() throws Exception {
        when(orderDao.findByUserId(10L)).thenReturn(List.of(order));

        mockMvc.perform(get("/orders/user/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].userId").value(10));

        verify(orderDao).findByUserId(10L);
    }

    @Test
    void findByUserIdShouldReturnEmptyListWhenNoOrdersExist() throws Exception {
        when(orderDao.findByUserId(99L)).thenReturn(List.of());

        mockMvc.perform(get("/orders/user/99"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void findByStatusShouldReturnOrdersWithRequestedStatus() throws Exception {
        when(orderDao.findByStatus(Order.OrderStatus.NEW)).thenReturn(List.of(order));

        mockMvc.perform(get("/orders/status/NEW"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("NEW"));

        verify(orderDao).findByStatus(Order.OrderStatus.NEW);
    }

    @Test
    void findByStatusShouldReturnBadRequestForUnknownStatus() throws Exception {
        mockMvc.perform(get("/orders/status/UNKNOWN")).andExpect(status().isBadRequest());
        verifyNoInteractions(orderDao);
    }

    @Test
    void findAllShouldReturnAllOrders() throws Exception {
        Order secondOrder = order.withId(2L).withStatus(Order.OrderStatus.PAID);
        when(orderDao.findAll()).thenReturn(List.of(order, secondOrder));

        mockMvc.perform(get("/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].status").value("NEW"))
                .andExpect(jsonPath("$[1].status").value("PAID"));

        verify(orderDao).findAll();
    }

    @Test
    void findAllShouldReturnEmptyListWhenNoOrdersExist() throws Exception {
        when(orderDao.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/orders"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }
}
