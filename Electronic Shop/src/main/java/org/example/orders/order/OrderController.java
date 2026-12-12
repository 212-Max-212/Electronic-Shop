package org.example.orders.order;

import org.example.orders.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderDao orderDao;
    private final OrderService orderService;

    public OrderController(OrderDao orderDao, OrderService orderService) {
        this.orderDao = orderDao;
        this.orderService = orderService;
    }

    @PostMapping("/checkout")
    @ResponseStatus(HttpStatus.CREATED)
    public Order checkout(@RequestBody CheckoutRequest request) {
        try {
            return orderService.placeOrder(request.userId(), request.addressId(), request.quantities());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    @PostMapping("/{orderId}/cancel")
    public Order cancel(@PathVariable Long orderId, @RequestBody CancelOrderRequest request) {
        try {
            return orderService.cancelOrder(request.userId(), orderId);
        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public Order findById(@PathVariable Long id) {
        try {
            return orderDao.findById(id);
        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    @GetMapping("/user/{userId}")
    public List<Order> findByUserId(@PathVariable Long userId) {
        return orderDao.findByUserId(userId);
    }

    @GetMapping("/status/{status}")
    public List<Order> findByStatus(@PathVariable Order.OrderStatus status) {
        return orderDao.findByStatus(status);
    }

    @GetMapping
    public List<Order> findAll() {
        return orderDao.findAll();
    }
}
