package org.example.orders.order_item;

import java.util.*;

public class MemoryOrderItemDao implements OrderItemDao {

    private final Map<Long, OrderItem> orderItems = new HashMap<>();
    private long sequence = 0;

    @Override
    public OrderItem create(OrderItem orderItem) {
        OrderItem newItem = orderItem.withId(++sequence);
        orderItems.put(newItem.id(), newItem);
        return newItem;
    }

    @Override
    public OrderItem findById(Long id) {
        return orderItems.get(id);
    }

    @Override
    public List<OrderItem> findByOrderId(Long orderId) {
        return orderItems.values().stream()
                .filter(item -> item.orderId().equals(orderId))
                .toList();
    }

    @Override
    public List<OrderItem> findByProductId(Long productId) {
        return orderItems.values().stream()
                .filter(item -> item.productId().equals(productId))
                .toList();
    }

    @Override
    public void update(OrderItem orderItem) {
        if (orderItem.id() == null ||
                !orderItems.containsKey(orderItem.id())) {
            throw new IllegalArgumentException("Order item not found");
        }

        orderItems.put(orderItem.id(), orderItem);
    }

    @Override
    public void delete(Long id) {
        orderItems.remove(id);
    }
}