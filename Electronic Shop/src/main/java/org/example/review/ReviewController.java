package org.example.review;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
public class ReviewController {

    private final ReviewDao reviewDao;

    public ReviewController(ReviewDao reviewDao) {
        this.reviewDao = reviewDao;
    }

    @PostMapping("/products/{productId}/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    public Review create(@PathVariable Long productId, @RequestBody Review review) {
        if (review == null || !productId.equals(review.productId()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product ID does not match request path");

        return reviewDao.create(review);
    }

    @GetMapping("/products/{productId}/reviews")
    public List<Review> findByProductId(@PathVariable Long productId) {
        return reviewDao.findByProductId(productId);
    }

    @DeleteMapping("/reviews/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        try {
            reviewDao.delete(id);
        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }
}
