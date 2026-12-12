package org.example.product;

import java.math.BigDecimal;
import java.util.List;

public interface ProductDao {

    Product create(Product product);

    Product findById(Long id);

    Product findByName(String name);

    List<Product> findByCategory(Long categoryId);

    List<Product> findByBrand(Long brandId);

    List<Product> findAllAvailable();

    List<Product> findInPriceRange(BigDecimal lowerPrice, BigDecimal upperPrice);

    List<Product> findAll(int limit, int offset);

    void decreaseStock(Long productId, int quantity);

    void increaseStock(Long productId, int quantity);

    long countAll();

    void update(Product product);

    void deactivate(Long id);

    void reactivate(Long id);
}
