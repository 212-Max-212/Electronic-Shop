package org.example.orders.order_item;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/orders/{orderId}/items")
public class OrderItemController {

    private final OrderItemDao orderItemDao;

    public OrderItemController(OrderItemDao orderItemDao) {
        this.orderItemDao = orderItemDao;
    }

    @GetMapping("/{productId}")
    public OrderItem findByOrderIdAndProductId(@PathVariable Long orderId, @PathVariable Long productId) {
        try {
            return orderItemDao.findByOrderIdAndProductId(orderId, productId);
        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    @GetMapping
    public List<OrderItem> findByOrderId(@PathVariable Long orderId) {
        return orderItemDao.findByOrderId(orderId);
    }
}
