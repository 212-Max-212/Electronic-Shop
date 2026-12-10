package org.example.category;

import org.example.rest.RestClient;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class RestCategoryDao implements CategoryDao {

    private final RestClient restClient;

    public RestCategoryDao(RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public Category create(Category category) {
        return restClient.post("/categories", category, Category.class);
    }

    @Override
    public Category findById(Long id) {
        return restClient.get("/categories/" + id, Category.class);
    }

    @Override
    public Category findByName(String name) {
        String encodedName = URLEncoder.encode(name, StandardCharsets.UTF_8);

        return restClient.get("/categories/by-name?name=" + encodedName, Category.class);
    }

    @Override
    public Category findParentCategory(Category category) {
        if (category == null || category.id() == null)
            throw new IllegalArgumentException("Category must have an id");

        return restClient.get("/categories/" + category.id() + "/parent", Category.class);
    }

    @Override
    public List<Category> findAll() {
        return restClient.getList("/categories", Category.class);
    }

    @Override
    public List<Category> findByParentId(Long parentId) {
        if (parentId == null)
            return findRootCategories();

        return restClient.getList("/categories/by-parent?parentId=" + parentId, Category.class);
    }

    @Override
    public List<Category> findRootCategories() {
        return restClient.getList("/categories/roots", Category.class);
    }

    @Override
    public void update(Category category) {
        restClient.put("/categories/" + category.id(), category);
    }

    @Override
    public void delete(Long id) {
        restClient.delete("/categories/" + id);
    }
}
