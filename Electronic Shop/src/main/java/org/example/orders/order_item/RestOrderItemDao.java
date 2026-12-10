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
        return restClient.post("/orders/" + item.orderId() + "/items", item, OrderItem.class);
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
        restClient.put("/orders/" + item.orderId() + "/items/" + item.productId(), item);
    }

    @Override
    public void delete(Long orderId, Long productId) {
        restClient.delete("/orders/" + orderId + "/items/" + productId);
    }

    @Override
    public void deleteByOrderId(Long orderId) {
        restClient.delete("/orders/" + orderId + "/items");
    }
}
