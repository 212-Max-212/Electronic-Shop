package org.example.orders.order_item;

import lombok.With;

import java.math.BigDecimal;

@With
public record OrderItem(
        Long orderId,
        Long productId,
        String productName,
        int quantity,
        BigDecimal price
) {
}
