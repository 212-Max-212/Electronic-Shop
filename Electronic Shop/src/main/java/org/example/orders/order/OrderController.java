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
    public Order checkout(@RequestBody CheckoutRequest request) {
        return orderService.placeOrder(request.userId(), request.addressId(), request.quantities());
    }

    @PostMapping("/{orderId}/cancel")
    public Order cancel(@PathVariable Long orderId, @RequestBody CancelOrderRequest request) {
        orderService.cancelOrder(request.userId(), orderId);
        return orderDao.findById(orderId);
    }


    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Order create(@RequestBody Order order) {
        try {
            return orderDao.create(order);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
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

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void update(@PathVariable Long id, @RequestBody Order order) {
        try {
            orderDao.update(new Order(
                    id,
                    order.userId(),
                    order.addressId(),
                    order.status(),
                    order.totalPrice(),
                    order.createdAt()
            ));
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        try {
            orderDao.delete(id);
        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }
}
