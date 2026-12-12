package org.example.ui.cart;

import org.example.product.Product;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Cart {

    public record Line(Product product, int quantity) {
    }

    private final Map<Long, Line> lines = new LinkedHashMap<>();

    public void add(Product product) {
        if (product == null || !product.active() || product.stock() <= 0) return;

        if (lines.containsKey(product.id())) changeQuantity(product.id(), 1);
        else lines.put(product.id(), new Line(product, 1));
    }

    public void changeQuantity(Long productId, int change) {
        Line line = lines.get(productId);
        if (line == null) return;

        int quantity = line.quantity() + change;

        if (quantity <= 0) lines.remove(productId);
        else if (quantity <= line.product().stock()) lines.put(productId, new Line(line.product(), quantity));
    }

    public void remove(Long productId) {
        lines.remove(productId);
    }

    public void clear() {
        lines.clear();
    }

    public boolean isEmpty() {
        return lines.isEmpty();
    }

    public List<Line> lines() {
        return List.copyOf(lines.values());
    }

    public BigDecimal total() {
        return lines.values()
                .stream()
                .map(l -> l.product().price().multiply(BigDecimal.valueOf(l.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Map<Long, Integer> quantities() {
        return lines
                .values()
                .stream()
                .collect(Collectors.toMap(l -> l.product().id(), Line::quantity));
    }
}