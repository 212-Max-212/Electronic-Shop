package org.example.orders.order;

import java.util.*;

public class MemoryOrderDao implements OrderDao {

    private final Map<Long, Order> orders = new HashMap<>();
    private long sequence = 0;

    @Override
    public Order create(Order order) {
        Order newOrder = order.withId(++sequence);
        orders.put(newOrder.id(), newOrder);
        return newOrder;
    }

    @Override
    public Order findById(Long id) {
        return orders.get(id);
    }

    @Override
    public List<Order> findByUserId(Long userId) {
        return orders.values().stream()
                .filter(order -> order.userId().equals(userId))
                .toList();
    }

    @Override
    public List<Order> findByStatus(OrderStatus status) {
        return orders.values().stream()
                .filter(order -> order.status() == status)
                .toList();
    }

    @Override
    public List<Order> findAll() {
        return List.copyOf(orders.values());
    }

    @Override
    public void update(Order order) {
        if (order.id() == null || !orders.containsKey(order.id())) {
            throw new IllegalArgumentException("Order not found");
        }

        orders.put(order.id(), order);
    }

    @Override
    public void delete(Long id) {
        orders.remove(id);
    }
}