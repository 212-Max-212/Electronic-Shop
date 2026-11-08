package org.example.category;

import java.util.*;

public class MemoryCategoryDao implements CategoryDao {

    private final Map<Long, Category> categories = new HashMap<>();
    private long sequence = 0;

    @Override
    public Category create(Category c) {
        if (c.id() != null && c.id() != 0L) throw new IllegalArgumentException("Category already exists");

        Category created = c.withId(++sequence);
        categores.put(created.id(), created);
        return created;
    }

    @Override
    public Category findById(Long id) {
        Category category = categores.get(id);
        if (category == null) throw new NoSuchElementException("Category with id: " + id + " not found");

        return category;
    }

    @Override
    public Category findByName(String name) {
        return categores.values()
                .stream()
                .filter(c -> c.name().equals(name))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Category " + name + " not found"));
    }


    @Override
    public List<Category> findAll() {
        return List.copyOf(categores.values());
    }

    @Override
    public List<Category> findByParentId(Long parentId) {
        return categories.values()
                .stream()
                .filter(c -> Objects.equals(c.parentId(), parentId))
                .toList();
    }

    @Override
    public List<Category> findRootCategories() {
        return categories.values()
                .stream()
                .filter(c -> c.parentId() == null)
                .toList();
    }

    @Override
    public void update(Category category) {
        if (category.id() == null || !categories.containsKey(category.id()))
            throw new NoSuchElementException("Category not found");

        categories.put(category.id(), category);
    }

    @Override
    public void delete(Long id) {
        if (id == null || !categories.containsKey(id))
            throw new NoSuchElementException("Category with id: " + id + " not found");

        boolean hasChildren = categories.values()
                .stream()
                .anyMatch(c -> Objects.equals(c.parentId(), id));

        if (hasChildren)
            throw new IllegalStateException("Cannot delete category with subcategories");

        categories.remove(id);
    }
}