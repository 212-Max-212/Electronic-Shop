package org.example.orders.order;

import lombok.With;

import java.math.BigDecimal;
import java.time.Instant;

@With
public record Order(
        Long id,
        Long userId,
        Long addressId,
        OrderStatus status,
        BigDecimal totalPrice,
        Instant createdAt
) {
    public enum OrderStatus {
        PENDING,
        PAID,
        SHIPPED,
        DELIVERED,
        CANCELLED
    }
}
