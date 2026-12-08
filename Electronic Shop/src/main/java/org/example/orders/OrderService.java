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
import org.example.user.UserSession;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class OrderService {

    private final ProductDao productDao;
    private final AddressDao addressDao;
    private final OrderDao orderDao;
    private final OrderItemDao orderItemDao;
    private final UserSession userSession;

    public OrderService(
            ProductDao productDao,
            AddressDao addressDao,
            OrderDao orderDao,
            OrderItemDao orderItemDao,
            UserSession userSession
    ) {
        this.productDao = productDao;
        this.addressDao = addressDao;
        this.orderDao = orderDao;
        this.orderItemDao = orderItemDao;
        this.userSession = userSession;
    }

    private record PreparedItem(Product product, int quantity) {
    }

    public Order placeOrder(Long addressId, Map<Long, Integer> cart) {

        // 1. Check authentication.
        User user = userSession.getCurrentUser();
        if (user == null || !user.active())
            throw new IllegalStateException("User is not logged in or is inactive");

        // 2. Check cart.
        if (cart == null || cart.isEmpty())
            throw new IllegalArgumentException("Cart is empty");

        // 3. Check delivery address.
        Address address = addressDao.findById(addressId);
        if (!Objects.equals(address.userId(), user.id()))
            throw new IllegalArgumentException("Address does not belong to this user");
        if (!address.active())
            throw new IllegalArgumentException("Address is inactive");

        // 4. Validate products and calculate total.
        List<PreparedItem> preparedItems = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (Map.Entry<Long, Integer> entry : cart.entrySet()) {
            Long productId = entry.getKey();
            Integer quantity = entry.getValue();

            if (productId == null || quantity == null || quantity <= 0)
                throw new IllegalArgumentException("Invalid cart item");

            // The database column is SMALLINT.
            if (quantity > Short.MAX_VALUE)
                throw new IllegalArgumentException("Product quantity is too large");

            Product product = productDao.findById(productId);

            if (!product.active())
                throw new IllegalStateException("Product is inactive: " + product.name());
            if (product.stock() < quantity)
                throw new IllegalStateException("Not enough stock for product: " + product.name());
            if (product.price() == null || product.price().signum() < 0)
                throw new IllegalStateException("Invalid price for product: " + product.name());

            preparedItems.add(new PreparedItem(product, quantity));
            total = total.add(product.price().multiply(BigDecimal.valueOf(quantity)));
        }

        total = total.setScale(2, RoundingMode.HALF_UP);

        // 5. Create order and its items, then update stock.
        Order createdOrder = null;
        List<Product> updatedProducts = new ArrayList<>();

        try {
            createdOrder = orderDao.create(new Order(
                    null,
                    user.id(),
                    address.id(),
                    Order.OrderStatus.PENDING,
                    total,
                    Instant.now()
            ));

            for (PreparedItem item : preparedItems) {
                Product product = item.product();
                int quantity = item.quantity();

                orderItemDao.create(new OrderItem(
                        createdOrder.id(),
                        product.id(),
                        product.name(),
                        quantity,
                        product.price()
                ));
                productDao.update(product.withStock(product.stock() - quantity));
                updatedProducts.add(product);
            }
            return createdOrder;
        } catch (RuntimeException exception) {
            // Try to restore stock if something failed.
            for (Product product : updatedProducts) {
                try {
                    productDao.update(product);
                } catch (RuntimeException rollbackException) {
                    exception.addSuppressed(rollbackException);
                }
            }

            // Remove created order items and cancel the order.
            if (createdOrder != null) {
                try {
                    orderItemDao.deleteByOrderId(createdOrder.id());
                } catch (RuntimeException rollbackException) {
                    exception.addSuppressed(rollbackException);
                }

                try {
                    orderDao.delete(createdOrder.id());
                } catch (RuntimeException rollbackException) {
                    exception.addSuppressed(rollbackException);
                }
            }
            throw new IllegalStateException("Failed to create order", exception);
        }
    }

    public void cancelOrder(Long userId, Long orderId) {
        if (userId == null || orderId == null)
            throw new IllegalArgumentException("User ID and order ID are required");

        Order order = orderDao.findById(orderId);

        if (!Objects.equals(order.userId(), userId))
            throw new IllegalArgumentException("You cannot cancel another user's order");
        if (order.status() != Order.OrderStatus.PENDING)
            throw new IllegalStateException("Only pending orders can be cancelled");

        List<OrderItem> items = orderItemDao.findByOrderId(orderId);
        List<Product> restoredProducts = new ArrayList<>();

        try {
            for (OrderItem item : items) {
                Product product = productDao.findById(item.productId());

                Product restored = product.withStock(product.stock() + item.quantity());

                productDao.update(restored);
                restoredProducts.add(product);
            }

            orderDao.update(order.withStatus(Order.OrderStatus.CANCELLED));
        } catch (RuntimeException exception) {
            // Restore the original stock if cancellation fails.
            for (Product product : restoredProducts) {
                try {
                    productDao.update(product);
                } catch (RuntimeException rollbackException) {
                    exception.addSuppressed(rollbackException);
                }
            }

            throw new IllegalStateException("Failed to cancel order", exception);
        }
    }

}
