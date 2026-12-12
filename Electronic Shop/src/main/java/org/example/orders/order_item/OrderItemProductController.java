package org.example.orders.order_item;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/order-items")
public class OrderItemProductController {

    private final OrderItemDao orderItemDao;

    public OrderItemProductController(OrderItemDao orderItemDao) {
        this.orderItemDao = orderItemDao;
    }

    @GetMapping("/product/{productId}")
    public List<OrderItem> findByProductId(@PathVariable Long productId) {
        return orderItemDao.findByProductId(productId);
    }
}
