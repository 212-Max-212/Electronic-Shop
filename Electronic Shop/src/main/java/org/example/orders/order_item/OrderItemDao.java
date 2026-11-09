package org.example.orders.order_item;

import java.util.List;

public interface OrderItemDao {

    OrderItem create(OrderItem item);

    OrderItem findById(Long id);

    List<OrderItem> findByOrderId(Long orderId);

    List<OrderItem> findByProductId(Long productId);

    void update(OrderItem item);

    void delete(Long id);

    void deleteByOrderId(Long orderId);
}
