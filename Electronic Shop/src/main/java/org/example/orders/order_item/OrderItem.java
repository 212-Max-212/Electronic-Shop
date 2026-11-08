package org.example.order.order_item;

import lombok.With;

import java.math.BigDecimal;
import java.time.Instant;

@With
public record OrderItem(
        Long id,
        Long orderId,
        Long productId,
        String productName,
        BigDecimal price,
        int quantity
) {}