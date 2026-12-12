package org.example.image;

import org.example.rest.RestClient;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

public class RestImageDao implements ImageDao {

    private final RestClient restClient;

    public RestImageDao(RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public List<Image> findByProductId(Long productId) {
        if (productId == null)
            throw new IllegalArgumentException("Product ID cannot be null");

        return restClient.getList("/products/" + productId + "/images", Image.class);
    }

    @Override
    public Optional<Image> findMainByProductId(Long productId) {
        if (productId == null)
            throw new IllegalArgumentException("Product ID cannot be null");

        try {
            Image result = restClient.get("/products/" + productId + "/images/main", Image.class);
            return Optional.ofNullable(result);
        } catch (NoSuchElementException e) {
            return Optional.empty();
        }
    }

    @Override
    public void save(Image img) {
        if (img == null || img.productId() == null)
            throw new IllegalArgumentException("Image and product ID cannot be null");

        restClient.put("/products/" + img.productId() + "/images/" + img.sortOrder(), img);
    }

    @Override
    public void delete(Long productId, int sortOrder) {
        if (productId == null)
            throw new IllegalArgumentException("Product ID cannot be null");

        restClient.delete("/products/" + productId + "/images/" + sortOrder);
    }
}
