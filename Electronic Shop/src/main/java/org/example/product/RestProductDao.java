package org.example.product;

import org.example.rest.RestClient;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class RestProductDao implements ProductDao {

    private final RestClient restClient;

    public RestProductDao(RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public Product create(Product product) {
        if (product == null)
            throw new IllegalArgumentException("Product cannot be null");

        return restClient.post("/products", product, Product.class);
    }

    @Override
    public Product findById(Long id) {
        if (id == null)
            throw new IllegalArgumentException("Product ID cannot be null");

        return restClient.get("/products/" + id, Product.class);
    }

    @Override
    public Product findByName(String name) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Product name cannot be empty");

        String encodedName = URLEncoder.encode(name.trim(), StandardCharsets.UTF_8);

        return restClient.get("/products/by-name?name=" + encodedName, Product.class);
    }

    @Override
    public List<Product> findByCategory(Long categoryId) {
        if (categoryId == null)
            throw new IllegalArgumentException("Category ID cannot be null");

        return restClient.getList("/products/category/" + categoryId, Product.class);
    }

    @Override
    public List<Product> findByBrand(Long brandId) {
        if (brandId == null)
            throw new IllegalArgumentException("Brand ID cannot be null");

        return restClient.getList("/products/brand/" + brandId, Product.class);
    }

    @Override
    public List<Product> findAllAvailable() {
        return restClient.getList("/products/available", Product.class);
    }

    @Override
    public List<Product> findInPriceRange(BigDecimal lowerPrice, BigDecimal upperPrice) {
        if (lowerPrice == null || upperPrice == null
                || lowerPrice.compareTo(BigDecimal.ZERO) < 0
                || upperPrice.compareTo(BigDecimal.ZERO) < 0
                || lowerPrice.compareTo(upperPrice) > 0) {
            throw new IllegalArgumentException("Invalid price range");
        }

        return restClient.getList(
                "/products/price-range?lowerPrice=" + lowerPrice + "&upperPrice=" + upperPrice, Product.class
        );
    }

    @Override
    public List<Product> findAll(int limit, int offset) {
        return restClient.getList("/products?limit=" + limit + "&offset=" + offset, Product.class);
    }

    @Override
    public void decreaseStock(Long productId, int quantity) {
        throw new UnsupportedOperationException("Cannot decrease stock");
    }

    @Override
    public void increaseStock(Long productId, int quantity) {
        throw new UnsupportedOperationException("Cannot increase stock");
    }

    @Override
    public long countAll() {
        return restClient.get("/products/count", Long.class);
    }

    @Override
    public void update(Product product) {
        if (product == null || product.id() == null)
            throw new IllegalArgumentException("Product and product ID cannot be null");

        restClient.put("/products/" + product.id(), product);
    }

    @Override
    public void deactivate(Long id) {
        if (id == null)
            throw new IllegalArgumentException("Product ID cannot be null");

        restClient.patch("/products/" + id + "/deactivate", null);
    }

    @Override
    public void reactivate(Long id) {
        if (id == null)
            throw new IllegalArgumentException("Product ID cannot be null");

        restClient.patch("/products/" + id + "/reactivate", null);
    }
}
