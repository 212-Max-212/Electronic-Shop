package org.example.image;

import org.example.rest.RestClient;

import java.util.List;
import java.util.Optional;
import java.util.NoSuchElementException;

public class RestImageDao implements ImageDao {

    private final RestClient restClient;

    public RestImageDao(RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public List<Image> findByProductId(Long productId) {
        return restClient.getList("/products/" + productId + "/images", Image.class);
    }

    @Override
    public Optional<Image> findMainByProductId(Long productId) {
        try {
            Image result = restClient.get("/products/" + productId + "/images/main", Image.class);
            return Optional.ofNullable(result);
        } catch (NoSuchElementException e) {
            return Optional.empty();
        }
    }

    @Override
    public void save(Image img) {
        restClient.put("/products/" + img.productId() + "/images/" + img.sortOrder(), img);
    }

    @Override
    public void delete(Long productId, int sortOrder) {
        restClient.delete("/products/" + productId + "/images/" + sortOrder);
    }
}
