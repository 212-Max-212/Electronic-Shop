package org.example.orders.order_item;

import lombok.With;

import java.math.BigDecimal;

@With
public record OrderItem(
        Long id,
        Long orderId,
        Long productId,
        String productName,
        BigDecimal price,
        int quantity
) {
}
