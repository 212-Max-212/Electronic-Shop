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
        return restClient.post("/products", product, Product.class);
    }

    @Override
    public Product findById(Long id) {
        return restClient.get("/products/" + id, Product.class);
    }

    @Override
    public Product findByName(String name) {
        String encodedName = URLEncoder.encode(name, StandardCharsets.UTF_8);

        return restClient.get("/products/by-name?name=" + encodedName, Product.class);
    }

    @Override
    public List<Product> findByCategory(Long categoryId) {
        return restClient.getList("/products/category/" + categoryId, Product.class);
    }

    @Override
    public List<Product> findByBrand(Long brandId) {
        return restClient.getList("/products/brand/" + brandId, Product.class);
    }

    @Override
    public List<Product> findAllAvailable() {
        return restClient.getList("/products/available", Product.class);
    }

    @Override
    public List<Product> findInPriceRange(BigDecimal lowerPrice, BigDecimal upperPrice) {
        return restClient.getList(
                "/products/price-range?lowerPrice=" + lowerPrice + "&upperPrice=" + upperPrice, Product.class
        );
    }

    @Override
    public List<Product> findAll() {
        return restClient.getList("/products", Product.class);
    }

    @Override
    public void update(Product product) {
        restClient.put("/products/" + product.id(), product);
    }

    @Override
    public void deactivate(Long id) {
        restClient.patch("/products/" + id + "/deactivate", null);
    }

    @Override
    public void reactivate(Long id) {
        restClient.patch("/products/" + id + "/reactivate", null);
    }
}
