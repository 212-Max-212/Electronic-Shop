package org.example.image;

import java.util.List;
import java.util.Optional;

public interface imageDao {

    List<image> findByProductId(Long productId);

    Optional<image> findMainByProductId(Long productId);

    void save(image img);

    void delete(Long productId, int sortOrder);
}