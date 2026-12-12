package org.example.orders.order;

import java.util.Map;

public record CheckoutRequest(
        Long userId,
        Long addressId,
        Map<Long, Integer> quantities
) {
}
