package org.example.product;

import java.math.BigDecimal;
import java.util.*;

public class InMemoryProductDao implements ProductDao {

    private final Map<Long, Product> data = new HashMap<>();
    private long sequence = 0;

    @Override
    public Product create(Product p) {
        if (p.id() != null && p.id() != 0) throw new IllegalArgumentException("Product already exists");

        Product created = p.withId(++sequence);
        data.put(created.id(), created);
        return created;
    }

    @Override
    public Product findById(Long id) {
        Product product = data.get(id);
        if (product == null) throw new NoSuchElementException("Product not found: " + id);

        return product;
    }

    @Override
    public Product findByName(String name) {
        return data.values()
                .stream()
                .filter(p -> p.name().equals(name))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Product not found: " + name));
    }

    @Override
    public List<Product> findByCategory(Long categoryId) {
        return data.values()
                .stream()
                .filter(p -> Objects.equals(p.categoryId(),categoryId))
                .toList();
    }

    @Override
    public List<Product> findByBrand(Long brandId) {
        return data.values()
                .stream()
                .filter(p -> Objects.equals(p.brandId(),brandId))
                .toList();
    }

    @Override
    public List<Product> findAllAvailable() {
        return data.values()
                .stream()
                .filter(Product::active)
                .filter(p -> p.stock() > 0)
                .toList();
    }

    @Override
    public List<Product> findInPriceRange(BigDecimal lowerPrice, BigDecimal upperPrice) {
        if(lowerPrice.compareTo(upperPrice) > 0) throw new IllegalArgumentException("Lower price is greater than upper price");
        return data.values()
                .stream()
                .filter(p -> p.price().compareTo(lowerPrice) >= 0 && p.price().compareTo(upperPrice) <= 0)
                .toList();
    }

    @Override
    public List<Product> findAll() {
        return List.copyOf(data.values());
    }

    @Override
    public void update(Product p) {
        if (p.id() == null || !data.containsKey(p.id()))
            throw new NoSuchElementException("Product not found: " + p.id());
        data.put(p.id(), p);
    }

    @Override
    public void deactivate(Long id) {
        if (id == null || !data.containsKey(id)) return;
        data.computeIfPresent(id, (key, product) -> product.withActive(false));
    }
}
