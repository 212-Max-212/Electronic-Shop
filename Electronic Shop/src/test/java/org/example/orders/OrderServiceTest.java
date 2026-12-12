package org.example.orders;

import org.example.orders.address.Address;
import org.example.orders.address.AddressDao;
import org.example.orders.order.Order;
import org.example.orders.order.OrderDao;
import org.example.orders.order_item.OrderItem;
import org.example.orders.order_item.OrderItemDao;
import org.example.product.Product;
import org.example.product.ProductDao;
import org.example.user.User;
import org.example.user.UserDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class OrderServiceTest {

    private ProductDao productDao;
    private AddressDao addressDao;
    private OrderDao orderDao;
    private OrderItemDao orderItemDao;
    private UserDao userDao;
    private OrderService orderService;

    private User user;
    private Address address;
    private Product product;
    private Order order;

    @BeforeEach
    void setUp() {
        productDao = mock(ProductDao.class);
        addressDao = mock(AddressDao.class);
        orderDao = mock(OrderDao.class);
        orderItemDao = mock(OrderItemDao.class);
        userDao = mock(UserDao.class);

        orderService = new OrderService(
                productDao,
                addressDao,
                orderDao,
                orderItemDao,
                userDao
        );

        user = new User(
                1L,
                "John",
                "Doe",
                "john@example.com",
                "hashed_password",
                User.Role.USER,
                "+421900123456",
                true,
                LocalDate.of(2000, 1, 1)
        );

        address = new Address(
                1L,
                1L,
                "Main Street",
                "10",
                "Kosice",
                "04001",
                "SK",
                true
        );

        product = new Product(
                10L,
                "Phone",
                "Model X",
                "Test description",
                new BigDecimal("499.99"),
                10,
                "Test specs",
                1L,
                1L,
                true,
                Instant.now()
        );

        order = new Order(
                100L,
                1L,
                1L,
                Order.OrderStatus.NEW,
                new BigDecimal("999.98"),
                Instant.now()
        );

        when(userDao.findById(1L)).thenReturn(user);
        when(addressDao.findById(1L)).thenReturn(address);
        when(productDao.findById(10L)).thenReturn(product);
        when(orderDao.create(any(Order.class))).thenReturn(order);
    }

    @Test
    void placeOrderShouldCreateOrder() {
        Order result = orderService.placeOrder(1L, 1L, Map.of(10L, 2));
        assertEquals(order, result);

        verify(orderDao).create(any(Order.class));
        verify(productDao).decreaseStock(10L, 2);
        verify(orderItemDao).create(any(OrderItem.class));
    }

    @Test
    void placeOrderShouldCalculateTotalPrice() {
        orderService.placeOrder(1L, 1L, Map.of(10L, 2));
        verify(orderDao).create(argThat(created -> created.totalPrice().compareTo(new BigDecimal("999.98")) == 0));
    }

    @Test
    void placeOrderShouldRoundTotalPrice() {
        Product fractionalProduct = product.withPrice(new BigDecimal("10.005"));
        when(productDao.findById(10L)).thenReturn(fractionalProduct);

        orderService.placeOrder(1L, 1L, Map.of(10L, 1));
        verify(orderDao).create(argThat(created -> created.totalPrice().compareTo(new BigDecimal("10.01")) == 0));
    }

    @Test
    void placeOrderShouldCreateOrderItemWithProductData() {
        orderService.placeOrder(1L, 1L, Map.of(10L, 2));

        verify(orderItemDao).create(argThat(item ->
                item.orderId().equals(100L)
                        && item.productId().equals(10L)
                        && item.productName().equals("Phone")
                        && item.quantity() == 2
                        && item.price().compareTo(new BigDecimal("499.99")) == 0
        ));
    }

    @Test
    void placeOrderShouldDecreaseProductStock() {
        orderService.placeOrder(1L, 1L, Map.of(10L, 3));
        verify(productDao).decreaseStock(10L, 3);
    }

    @Test
    void placeOrderShouldRejectNullUserId() {
        assertThrows(
                IllegalArgumentException.class, () -> orderService.placeOrder(null, 1L, Map.of(10L, 1))
        );

        verifyNoInteractions(userDao, addressDao, productDao, orderDao, orderItemDao);
    }

    @Test
    void placeOrderShouldRejectMissingUser() {
        when(userDao.findById(1L)).thenReturn(null);

        assertThrows(
                IllegalStateException.class, () -> orderService.placeOrder(1L, 1L, Map.of(10L, 1))
        );

        verifyNoInteractions(addressDao, productDao, orderDao, orderItemDao);
    }

    @Test
    void placeOrderShouldRejectInactiveUser() {
        when(userDao.findById(1L)).thenReturn(user.withActive(false));

        assertThrows(
                IllegalStateException.class, () -> orderService.placeOrder(1L, 1L, Map.of(10L, 1))
        );

        verifyNoInteractions(addressDao, productDao, orderDao, orderItemDao);
    }

    @Test
    void placeOrderShouldRejectNullCart() {
        assertThrows(IllegalArgumentException.class, () -> orderService.placeOrder(1L, 1L, null));
        verifyNoInteractions(addressDao, productDao, orderDao, orderItemDao);
    }

    @Test
    void placeOrderShouldRejectEmptyCart() {
        assertThrows(IllegalArgumentException.class, () -> orderService.placeOrder(1L, 1L, Map.of()));
        verifyNoInteractions(addressDao, productDao, orderDao, orderItemDao);
    }

    @Test
    void placeOrderShouldRejectNullAddressId() {
        assertThrows(
                IllegalArgumentException.class, () -> orderService.placeOrder(1L, null, Map.of(10L, 1))
        );

        verifyNoInteractions(productDao, orderDao, orderItemDao);
    }

    @Test
    void placeOrderShouldRejectMissingAddress() {
        when(addressDao.findById(1L)).thenReturn(null);

        assertThrows(
                IllegalArgumentException.class, () -> orderService.placeOrder(1L, 1L, Map.of(10L, 1))
        );

        verifyNoInteractions(productDao, orderDao, orderItemDao);
    }

    @Test
    void placeOrderShouldRejectAddressOfAnotherUser() {
        when(addressDao.findById(1L)).thenReturn(new Address(
                        1L,
                        2L,
                        "Main Street",
                        "10",
                        "Kosice",
                        "04001",
                        "SK",
                        true
                )
        );

        assertThrows(
                IllegalArgumentException.class, () -> orderService.placeOrder(1L, 1L, Map.of(10L, 1))
        );

        verifyNoInteractions(productDao, orderDao, orderItemDao);
    }

    @Test
    void placeOrderShouldRejectInactiveAddress() {
        when(addressDao.findById(1L)).thenReturn(address.withActive(false));

        assertThrows(
                IllegalArgumentException.class, () -> orderService.placeOrder(1L, 1L, Map.of(10L, 1))
        );

        verifyNoInteractions(productDao, orderDao, orderItemDao);
    }

    @Test
    void placeOrderShouldRejectNullProductId() {
        Map<Long, Integer> cart = new HashMap<>();
        cart.put(null, 1);

        assertThrows(IllegalArgumentException.class, () -> orderService.placeOrder(1L, 1L, cart));
        verifyNoInteractions(orderDao, orderItemDao);
    }

    @Test
    void placeOrderShouldRejectNullQuantity() {
        Map<Long, Integer> cart = new HashMap<>();
        cart.put(10L, null);

        assertThrows(IllegalArgumentException.class, () -> orderService.placeOrder(1L, 1L, cart));
        verifyNoInteractions(orderDao, orderItemDao);
    }

    @Test
    void placeOrderShouldRejectZeroQuantity() {
        assertThrows(
                IllegalArgumentException.class, () -> orderService.placeOrder(1L, 1L, Map.of(10L, 0))
        );

        verifyNoInteractions(orderDao, orderItemDao);
    }

    @Test
    void placeOrderShouldRejectNegativeQuantity() {
        assertThrows(
                IllegalArgumentException.class, () -> orderService.placeOrder(1L, 1L, Map.of(10L, -1))
        );

        verifyNoInteractions(orderDao, orderItemDao);
    }

    @Test
    void placeOrderShouldRejectQuantityAboveMaximum() {
        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.placeOrder(1L, 1L, Map.of(10L, Short.MAX_VALUE + 1))
        );

        verifyNoInteractions(orderDao, orderItemDao);
    }

    @Test
    void placeOrderShouldRejectInactiveProduct() {
        when(productDao.findById(10L)).thenReturn(product.withActive(false));

        assertThrows(
                IllegalStateException.class, () -> orderService.placeOrder(1L, 1L, Map.of(10L, 1))
        );

        verifyNoInteractions(orderDao, orderItemDao);
    }

    @Test
    void placeOrderShouldRejectInsufficientStock() {
        when(productDao.findById(10L)).thenReturn(product.withStock(1));

        assertThrows(
                IllegalStateException.class, () -> orderService.placeOrder(1L, 1L, Map.of(10L, 2))
        );

        verifyNoInteractions(orderDao, orderItemDao);
    }

    @Test
    void placeOrderShouldRejectNullProductPrice() {
        when(productDao.findById(10L)).thenReturn(product.withPrice(null));

        assertThrows(
                IllegalStateException.class, () -> orderService.placeOrder(1L, 1L, Map.of(10L, 1))
        );

        verifyNoInteractions(orderDao, orderItemDao);
    }

    @Test
    void placeOrderShouldRejectNegativeProductPrice() {
        when(productDao.findById(10L)).thenReturn(product.withPrice(new BigDecimal("-1.00")));

        assertThrows(
                IllegalStateException.class, () -> orderService.placeOrder(1L, 1L, Map.of(10L, 1))
        );

        verifyNoInteractions(orderDao, orderItemDao);
    }

    @Test
    void cancelOrderShouldRestoreProductStock() {
        when(orderDao.findById(100L)).thenReturn(order);
        when(orderItemDao.findByOrderId(100L)).thenReturn(List.of(
                new OrderItem(100L, 10L, "Phone", 2, new BigDecimal("499.99"))
        ));

        Order result = orderService.cancelOrder(1L, 100L);

        assertEquals(Order.OrderStatus.CANCELLED, result.status());
        verify(productDao).increaseStock(10L, 2);
    }

    @Test
    void cancelOrderShouldUpdateOrderStatus() {
        when(orderDao.findById(100L)).thenReturn(order);
        when(orderItemDao.findByOrderId(100L)).thenReturn(List.of());

        orderService.cancelOrder(1L, 100L);
        verify(orderDao).update(order.withStatus(Order.OrderStatus.CANCELLED));
    }

    @Test
    void cancelOrderShouldReturnCancelledOrder() {
        when(orderDao.findById(100L)).thenReturn(order);
        when(orderItemDao.findByOrderId(100L)).thenReturn(List.of());

        Order result = orderService.cancelOrder(1L, 100L);
        assertEquals(order.withStatus(Order.OrderStatus.CANCELLED), result);
    }

    @Test
    void cancelOrderShouldRejectNullUserId() {
        assertThrows(IllegalArgumentException.class, () -> orderService.cancelOrder(null, 100L));
        verifyNoInteractions(orderDao, orderItemDao, productDao);
    }

    @Test
    void cancelOrderShouldRejectNullOrderId() {
        assertThrows(IllegalArgumentException.class, () -> orderService.cancelOrder(1L, null));
        verifyNoInteractions(orderDao, orderItemDao, productDao);
    }

    @Test
    void cancelOrderShouldRejectAnotherUsersOrder() {
        when(orderDao.findById(100L)).thenReturn(order.withUserId(2L));
        assertThrows(IllegalArgumentException.class, () -> orderService.cancelOrder(1L, 100L));

        verifyNoInteractions(orderItemDao, productDao);
        verify(orderDao, never()).update(any());
    }

    @Test
    void cancelOrderShouldRejectNonNewOrder() {
        when(orderDao.findById(100L)).thenReturn(order.withStatus(Order.OrderStatus.PAID));
        assertThrows(IllegalStateException.class, () -> orderService.cancelOrder(1L, 100L));

        verifyNoInteractions(orderItemDao, productDao);
        verify(orderDao, never()).update(any());
    }

    @Test
    void cancelOrderShouldHandleOrderWithoutItems() {
        when(orderDao.findById(100L)).thenReturn(order);
        when(orderItemDao.findByOrderId(100L)).thenReturn(List.of());

        assertDoesNotThrow(() -> orderService.cancelOrder(1L, 100L));

        verifyNoInteractions(productDao);
        verify(orderDao).update(order.withStatus(Order.OrderStatus.CANCELLED));
    }

    @Test
    void cancelOrderShouldRestoreStockForEveryItem() {
        when(orderDao.findById(100L)).thenReturn(order);
        when(orderItemDao.findByOrderId(100L)).thenReturn(List.of(
                new OrderItem(100L, 10L, "Phone", 2, new BigDecimal("499.99")),
                new OrderItem(100L, 20L, "Laptop", 3, new BigDecimal("999.99"))
        ));

        orderService.cancelOrder(1L, 100L);

        verify(productDao).increaseStock(10L, 2);
        verify(productDao).increaseStock(20L, 3);
    }
}
