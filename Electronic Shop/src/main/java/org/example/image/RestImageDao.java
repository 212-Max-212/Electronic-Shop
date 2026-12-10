package org.example.image;

import org.example.rest.RestClient;

import java.util.List;
import java.util.Optional;
import java.util.NoSuchElementException;

public class RestImageDao implements imageDao {

    private final RestClient restClient;

    public RestImageDao(RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public List<image> findByProductId(Long productId) {
        return restClient.getList("/products/" + productId + "/images", image.class);
    }

    @Override
    public Optional<image> findMainByProductId(Long productId) {
        try {
            image result = restClient.get("/products/" + productId + "/images/main", image.class);
            return Optional.ofNullable(result);
        } catch (NoSuchElementException e) {
            return Optional.empty();
        }
    }

    @Override
    public void save(image img) {
        restClient.put("/products/" + img.productId() + "/images/" + img.sortOrder(), img);
    }

    @Override
    public void delete(Long productId, int sortOrder) {
        restClient.delete("/products/" + productId + "/images/" + sortOrder);
    }
}
