package org.example.review;

import org.example.rest.RestClient;

import java.util.List;

public class RestReviewDao implements ReviewDao {

    private final RestClient restClient;

    public RestReviewDao(RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public Review create(Review review) {
        return restClient.post("/products/" + review.productId() + "/reviews", review, Review.class);
    }

    @Override
    public List<Review> findByProductId(Long productId) {
        return restClient.getList("/products/" + productId + "/reviews", Review.class);
    }

    @Override
    public void delete(Long id) {
        restClient.delete("/reviews/" + id);
    }
}
