package org.example.brand;

import org.example.rest.RestClient;

import java.util.List;
import java.util.NoSuchElementException;

public class RestBrandDao implements BrandDao {

    private final RestClient restClient;

    public RestBrandDao(RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public Brand create(Brand brand) {
        return restClient.post("/brands", brand, Brand.class);
    }

    @Override
    public Brand findById(Long id) {
        return restClient.get("/brands/" + id, Brand.class);
    }

    @Override
    public Brand findByName(String name) {
        return restClient
                .getList("/brands", Brand.class)
                .stream()
                .filter(brand -> brand.name().equalsIgnoreCase(name))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Brand not found: " + name));
    }

    @Override
    public List<Brand> findAll() {
        return restClient.getList("/brands", Brand.class);
    }

    @Override
    public void update(Brand brand) {
        restClient.put("/brands/" + brand.id(), brand);
    }

    @Override
    public void delete(Long id) {
        restClient.delete("/brands/" + id);
    }
}
