package org.example.outdated;

import org.example.product.Product;
import org.example.product.ProductDao;

import java.math.BigDecimal;
import java.util.*;

public class MemoryProductDao implements ProductDao {

    private final Map<Long, Product> products = new HashMap<>();
    private long sequence = 0;

    @Override
    public Product create(Product p) {
        if (p.id() != null && p.id() != 0L)
            throw new IllegalArgumentException("Product already exists");

        Product created = p.withId(++sequence);
        products.put(created.id(), created);

        return created;
    }

    @Override
    public Product findById(Long id) {
        Product product = products.get(id);
        if (product == null)
            throw new NoSuchElementException("Product with id: " + id + " not found");

        return product;
    }

    @Override
    public Product findByName(String name) {
        return products.values()
                .stream()
                .filter(p -> p.name().equals(name))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Product " + name + " not found"));
    }

    @Override
    public List<Product> findByCategory(Long categoryId) {
        return products.values()
                .stream()
                .filter(p -> Objects.equals(p.categoryId(), categoryId))
                .toList();
    }

    @Override
    public List<Product> findByBrand(Long brandId) {
        return products.values()
                .stream()
                .filter(p -> Objects.equals(p.brandId(), brandId))
                .toList();
    }

    @Override
    public List<Product> findAllAvailable() {
        return products.values()
                .stream()
                .filter(Product::active)
                .filter(p -> p.stock() > 0)
                .toList();
    }

    @Override
    public List<Product> findInPriceRange(BigDecimal lowerPrice, BigDecimal upperPrice) {
        if (lowerPrice.compareTo(upperPrice) > 0)
            throw new IllegalArgumentException("Lower price is greater than upper price");

        return products.values()
                .stream()
                .filter(p -> p.price().compareTo(lowerPrice) >= 0 && p.price().compareTo(upperPrice) <= 0)
                .toList();
    }

    @Override
    public List<Product> findAll(int limit, int offset) {
        return List.of();
    }

    @Override
    public long countAll() {
        return 0;
    }

    @Override
    public void update(Product p) {
        if (p.id() == null || !products.containsKey(p.id()))
            throw new NoSuchElementException("Product with id: " + p.id() + " not found");
        products.put(p.id(), p);
    }

    @Override
    public void deactivate(Long id) {
        if (!products.containsKey(id))
            throw new NoSuchElementException("Product with id: " + id + " not found");
        products.computeIfPresent(id, (key, product) -> product.withActive(false));
    }

    @Override
    public void reactivate(Long id) {
        if (!products.containsKey(id))
            throw new NoSuchElementException("Product with id: " + id + " not found");
        products.computeIfPresent(id, (key, product) -> product.withActive(true));
    }
}
