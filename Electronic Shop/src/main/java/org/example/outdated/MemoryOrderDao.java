package org.example.outdated;

import org.example.orders.order.Order;
import org.example.orders.order.OrderDao;

import java.util.*;

public class MemoryOrderDao implements OrderDao {

    private final Map<Long, Order> orders = new HashMap<>();
    private long sequence = 0;

    @Override
    public Order create(Order order) {
        if (order.id() != null && order.id() != 0L)
            throw new IllegalArgumentException("Order already exists");

        Order created = order.withId(++sequence);
        orders.put(created.id(), created);

        return created;
    }

    @Override
    public Order findById(Long id) {
        Order order = orders.get(id);
        if (order == null)
            throw new NoSuchElementException("Order with id: " + id + " not found");

        return order;
    }

    @Override
    public List<Order> findByUserId(Long userId) {
        return orders.values()
                .stream()
                .filter(order -> order.userId().equals(userId))
                .toList();
    }

    @Override
    public List<Order> findByStatus(Order.OrderStatus status) {
        return orders.values()
                .stream()
                .filter(order -> order.status() == status)
                .toList();
    }

    @Override
    public List<Order> findAll() {
        return List.copyOf(orders.values());
    }

    @Override
    public void update(Order order) {
        if (order.id() == null || !orders.containsKey(order.id()))
            throw new NoSuchElementException("Order with id: " + order.id() + " not found");

        orders.put(order.id(), order);
    }

    @Override
    public void delete(Long id) {
        Order order = findById(id);
        update(order.withStatus(Order.OrderStatus.CANCELLED));
    }
}
