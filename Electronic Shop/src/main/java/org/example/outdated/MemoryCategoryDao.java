package org.example.outdated;

import org.example.category.Category;
import org.example.category.CategoryDao;

import java.util.*;

public class MemoryCategoryDao implements CategoryDao {

    private final Map<Long, Category> categories = new HashMap<>();
    private long sequence = 0;


    public void load(Category category) {
        if (category.id() == null)
            throw new IllegalArgumentException("Category must have an ID");

        categories.put(category.id(), category);
        sequence = Math.max(sequence, category.id());
    }

    @Override
    public Category create(Category category) {
        if (category.id() != null && category.id() != 0L)
            throw new IllegalArgumentException("Category already exists");

        Category created = category.withId(++sequence);
        categories.put(created.id(), created);

        return created;
    }

    @Override
    public Category findById(Long id) {
        Category category = categories.get(id);
        if (category == null) throw new NoSuchElementException("Category with id: " + id + " not found");

        return category;
    }

    @Override
    public Category findByName(String name) {
        return categories.values()
                .stream()
                .filter(c -> c.name().equals(name))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Category " + name + " not found"));
    }

    @Override
    public Category findParentCategory(Category category) {
        if (category.parentId() == null) throw new NoSuchElementException("Category has no parent category");

        return findById(category.parentId());
    }

    @Override
    public List<Category> findAll() {
        return List.copyOf(categories.values());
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
            throw new NoSuchElementException("Category with id: " + category.id() + " not found");

        categories.put(category.id(), category);
    }

    @Override
    public void delete(Long id) {

        // check if category has subcategories
        if (categories.values()
                .stream()
                .anyMatch(c -> Objects.equals(c.parentId(), id))
        ) throw new IllegalStateException("Cannot delete category with subcategories");

        if (categories.remove(id) == null) throw new NoSuchElementException("Category with id: " + id + " not found");
    }
}
