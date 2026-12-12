package org.example.orders.order;

import org.example.rest.RestClient;

import java.util.List;

public class RestOrderDao implements OrderDao {

    private final RestClient restClient;

    public RestOrderDao(RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public Order create(Order order) {
        throw new UnsupportedOperationException("Use checkout to create an order");
    }

    @Override
    public Order findById(Long id) {
        return restClient.get("/orders/" + id, Order.class);
    }

    @Override
    public List<Order> findByUserId(Long userId) {
        return restClient.getList("/orders/user/" + userId, Order.class);
    }

    @Override
    public List<Order> findByStatus(Order.OrderStatus status) {
        return restClient.getList("/orders/status/" + status.name(), Order.class);
    }

    @Override
    public List<Order> findAll() {
        return restClient.getList("/orders", Order.class);
    }

    @Override
    public void update(Order order) {
        throw new UnsupportedOperationException("Orders cannot be updated directly");
    }
}
