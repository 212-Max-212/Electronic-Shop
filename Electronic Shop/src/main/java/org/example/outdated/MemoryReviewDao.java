package org.example.outdated;

import org.example.review.Review;
import org.example.review.ReviewDao;

import java.util.*;

public class MemoryReviewDao implements ReviewDao {

    private final Map<Long, Review> reviews = new HashMap<>();
    private long sequence = 0;

    @Override
    public Review create(Review review) {
        Review created = new Review(
                ++sequence,
                review.productId(),
                review.userId(),
                review.parentId(),
                review.text(),
                review.rating(),
                review.publishedAt()
        );

        reviews.put(created.id(), created);

        return created;
    }

    @Override
    public List<Review> findByProductId(Long productId) {
        return reviews.values()
                .stream()
                .filter(r -> Objects.equals(r.productId(), productId))
                .sorted(Comparator.comparing(Review::publishedAt))
                .toList();
    }

    @Override
    public void delete(Long id) {
        if (!reviews.containsKey(id)) {
            throw new NoSuchElementException("Review with id: " + id + " not found");
        }

        // Remove direct replies as well to avoid leaving replies without a parent review.
        reviews.values().removeIf(review ->
                Objects.equals(review.id(), id) || Objects.equals(review.parentId(), id)
        );
    }
}
