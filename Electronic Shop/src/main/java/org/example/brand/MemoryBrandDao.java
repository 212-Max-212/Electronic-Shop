package org.example.brand;

import java.util.*;

public class MemoryBrandDao implements BrandDao {

    private final Map<Long, Brand> brands = new HashMap<>();
    private long sequence = 0;

    @Override
    public Brand create(Brand brand) {
        if (brand.id() != null && brand.id() != 0)
            throw new IllegalArgumentException("Brand already exists");

        Brand created = brand.withId(++sequence);
        brands.put(created.id(), created);
        return created;
    }

    @Override
    public Brand findById(Long id) {
        Brand brand = brands.get(id);

        if (brand == null)
            throw new NoSuchElementException("Brand with id: " + id + " not found");

        return brand;
    }

    @Override
    public Brand findByName(String name) {
        return brands.values()
                .stream()
                .filter(b -> b.name().equals(name))
                .findFirst()
                .orElseThrow(() ->
                        new NoSuchElementException("Brand " + name + " not found"));
    }

    @Override
    public List<Brand> findAll() {
        return List.copyOf(brands.values());
    }

    @Override
    public void update(Brand brand) {
        if (brand.id() == null || !brands.containsKey(brand.id()))
            throw new NoSuchElementException("Brand not found");

        brands.put(brand.id(), brand);
    }

    @Override
    public void delete(Long id) {
        if (id == null || !brands.containsKey(id))
            throw new NoSuchElementException("Brand with id: " + id + " not found");

        brands.remove(id);
    }
}