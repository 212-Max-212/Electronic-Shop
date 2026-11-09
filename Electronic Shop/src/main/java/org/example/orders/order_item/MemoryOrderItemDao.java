package org.example.orders.order_item;

import java.util.*;

public class MemoryOrderItemDao implements OrderItemDao {

    private final Map<Long, OrderItem> orderItems = new HashMap<>();
    private long sequence = 0;

    @Override
    public OrderItem create(OrderItem orderItem) {
        if (orderItem.id() != null && orderItem.id() != 0L)
            throw new IllegalArgumentException("Order item already exists");

        OrderItem created = orderItem.withId(++sequence);
        orderItems.put(created.id(), created);

        return created;
    }

    @Override
    public OrderItem findById(Long id) {
        OrderItem orderItem = orderItems.get(id);
        if (orderItem == null)
            throw new NoSuchElementException("Order item with id: " + id + " not found");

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
        if (orderItem.id() == null || !orderItems.containsKey(orderItem.id()))
            throw new NoSuchElementException("Order item with id: " + orderItem.id() + " not found");

        orderItems.put(orderItem.id(), orderItem);
    }

    @Override
    public void delete(Long id) {
        if (orderItems.remove(id) == null)
            throw new NoSuchElementException("Order item with id: " + id + " not found");
    }

    @Override
    public void deleteByOrderId(Long orderId) {
        orderItems.values().removeIf(item -> item.orderId().equals(orderId));
    }
}
