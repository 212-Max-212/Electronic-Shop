package org.example.outdated;

import org.example.orders.order_item.OrderItem;
import org.example.orders.order_item.OrderItemDao;

import java.util.*;

public class MemoryOrderItemDao implements OrderItemDao {

    private record OrderItemKey(Long orderId, Long productId) {}

    private final Map<OrderItemKey, OrderItem> orderItems = new HashMap<>();

    @Override
    public OrderItem create(OrderItem orderItem) {
        OrderItemKey key = new OrderItemKey(
                orderItem.orderId(),
                orderItem.productId()
        );

        if (orderItems.containsKey(key))
            throw new IllegalArgumentException("Order item already exists");

        orderItems.put(key, orderItem);

        return orderItem;
    }

    @Override
    public OrderItem findByOrderIdAndProductId(Long orderId, Long productId) {
        OrderItemKey key = new OrderItemKey(orderId, productId);
        OrderItem orderItem = orderItems.get(key);

        if (orderItem == null)
            throw new NoSuchElementException(
                    "Order item not found for order: " + orderId +
                            ", product: " + productId
            );

        return orderItem;
    }

    @Override
    public List<OrderItem> findByOrderId(Long orderId) {
        return orderItems.values()
                .stream()
                .filter(item -> item.orderId().equals(orderId))
                .toList();
    }

    @Override
    public List<OrderItem> findByProductId(Long productId) {
        return orderItems.values()
                .stream()
                .filter(item -> item.productId().equals(productId))
                .toList();
    }

    @Override
    public void update(OrderItem orderItem) {
        OrderItemKey key = new OrderItemKey(
                orderItem.orderId(),
                orderItem.productId()
        );

        if (!orderItems.containsKey(key))
            throw new NoSuchElementException("Order item not found");

        orderItems.put(key, orderItem);
    }

    @Override
    public void delete(Long orderId, Long productId) {
        OrderItemKey key = new OrderItemKey(orderId, productId);

        if (orderItems.remove(key) == null)
            throw new NoSuchElementException("Order item not found");
    }

    @Override
    public void deleteByOrderId(Long orderId) {
        orderItems.values().removeIf(
                item -> item.orderId().equals(orderId)
        );
    }
}
