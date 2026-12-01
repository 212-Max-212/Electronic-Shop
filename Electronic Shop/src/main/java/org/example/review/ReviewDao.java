package org.example.review;

import java.util.List;

public interface ReviewDao {

    Review create(Review review);

    List<Review> findByProductId(Long productId);

    void delete(Long id);
}
