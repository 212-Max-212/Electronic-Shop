package org.example.image;

import java.util.List;
import java.util.Optional;

public interface ImageDao {

    List<Image> findByProductId(Long productId);

    Optional<Image> findMainByProductId(Long productId);

    void save(Image img);

    void delete(Long productId, int sortOrder);
}