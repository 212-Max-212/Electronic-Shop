package org.example.orders.order_item;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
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

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderItem create(@PathVariable Long orderId, @RequestBody OrderItem item) {
        if (item == null || !orderId.equals(item.orderId()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Order ID does not match request path");

        try {
            return orderItemDao.create(item);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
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

    @PutMapping("/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void update(@PathVariable Long orderId, @PathVariable Long productId, @RequestBody OrderItem item) {
        if (item == null || !orderId.equals(item.orderId()) || !productId.equals(item.productId()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Order item IDs do not match request path");

        try {
            orderItemDao.update(item);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    @DeleteMapping("/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long orderId, @PathVariable Long productId) {
        try {
            orderItemDao.delete(orderId, productId);
        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteByOrderId(@PathVariable Long orderId) {
        orderItemDao.deleteByOrderId(orderId);
    }
}
