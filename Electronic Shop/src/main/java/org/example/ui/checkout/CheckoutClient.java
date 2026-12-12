package org.example.ui.checkout;

import org.example.factory.Factory;
import org.example.orders.order.CheckoutRequest;
import org.example.orders.order.Order;

import java.util.Map;

public class CheckoutClient {

    public Order placeOrder(Long addressId, Map<Long, Integer> quantities) {
        var user = Factory.INSTANCE.getUserSession().getCurrentUser();

        if (user == null) throw new IllegalStateException("User is not logged in");
        if (quantities.isEmpty()) throw new IllegalStateException("Cart is empty");

        var request = new CheckoutRequest(user.id(), addressId, quantities);
        return Factory.INSTANCE.getRestClient().post("/orders/checkout", request, Order.class);
    }
}