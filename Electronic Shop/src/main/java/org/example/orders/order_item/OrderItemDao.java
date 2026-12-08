package org.example.orders.order_item;

import java.util.List;

public interface OrderItemDao {

    OrderItem create(OrderItem item);

    OrderItem findByOrderIdAndProductId(Long orderId, Long productId);

    List<OrderItem> findByOrderId(Long orderId);

    List<OrderItem> findByProductId(Long productId);

    void update(OrderItem item);

    void delete(Long orderId, Long productId);

    void deleteByOrderId(Long orderId);
}
