package org.example.orders.order_item;

import org.example.rest.RestClient;

import java.util.List;

public class RestOrderItemDao implements OrderItemDao {

    private final RestClient restClient;

    public RestOrderItemDao(RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public OrderItem create(OrderItem item) {
        throw new UnsupportedOperationException("Order items are created during checkout");
    }

    @Override
    public OrderItem findByOrderIdAndProductId(Long orderId, Long productId) {
        return restClient.get("/orders/" + orderId + "/items/" + productId, OrderItem.class);
    }

    @Override
    public List<OrderItem> findByOrderId(Long orderId) {
        return restClient.getList("/orders/" + orderId + "/items", OrderItem.class);
    }

    @Override
    public List<OrderItem> findByProductId(Long productId) {
        return restClient.getList("/order-items/product/" + productId, OrderItem.class);
    }

    @Override
    public void update(OrderItem item) {
        throw new UnsupportedOperationException("Order items cannot be updated directly");
    }

    @Override
    public void delete(Long orderId, Long productId) {
        throw new UnsupportedOperationException("Order items cannot be deleted directly");
    }

    @Override
    public void deleteByOrderId(Long orderId) {
        throw new UnsupportedOperationException("Order items cannot be deleted directly");
    }
}
