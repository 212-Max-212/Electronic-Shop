package org.example.category;

import java.util.List;

public interface CategoryDao {

    void load(Category category);

    Category create(Category category);

    Category findById(Long id);

    Category findByName(String name);

    Category findParentCategory(Category category);

    List<Category> findAll();

    List<Category> findByParentId(Long parentId);

    List<Category> findRootCategories();

    void update(Category category);

    void delete(Long id);
}
