package org.example.orders.order;

import java.util.List;

public interface OrderDao {

    Order create(Order order);

    Order findById(Long id);

    List<Order> findByUserId(Long userId);

    List<Order> findByStatus(Order.OrderStatus status);

    List<Orders> findAll();

    void update(Order order);

    void delete(Long id);
}
