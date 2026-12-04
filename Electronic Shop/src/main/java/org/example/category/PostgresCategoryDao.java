package org.example.category;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Repository
public class PostgresCategoryDao implements CategoryDao {

    private final JdbcTemplate jdbcTemplate;

    public PostgresCategoryDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Category> categoryMapper = (rs, rowNum) ->
            new Category(
                    rs.getLong("id"),
                    rs.getString("name"),
                    rs.getObject("parent_id", Long.class)
            );

    @Override
    public Category create(Category category) {
        if (category == null)
            throw new IllegalArgumentException("Category cannot be null");


        if (category.id() != null && !category.id().equals(0L))
            throw new IllegalArgumentException("Created category cannot have id");


        String query = """
                INSERT INTO category (name, parent_id)
                VALUES (?, ?)
                RETURNING id
                """;

        try {
            Long newId = jdbcTemplate.queryForObject(
                    query,
                    Long.class,
                    category.name(),
                    category.parentId()
            );

            return findById(newId);
        } catch (Exception e) {
            throw new IllegalStateException("Error creating category", e);
        }
    }

    @Override
    public Category findById(Long id) {
        String query = """
                SELECT id, name, parent_id
                FROM category
                WHERE id = ?
                """;

        List<Category> result = jdbcTemplate.query(query, categoryMapper, id);

        if (result.isEmpty())
            throw new NoSuchElementException("Category with id: " + id + " not found");

        return result.getFirst();
    }

    @Override
    public Category findByName(String name) {
        String query = """
                SELECT id, name, parent_id
                FROM category
                WHERE name = ?
                """;

        List<Category> result = jdbcTemplate.query(query, categoryMapper, name);

        if (result.isEmpty())
            throw new NoSuchElementException("Category " + name + " not found");

        return result.getFirst();
    }

    @Override
    public Category findParentCategory(Category category) {
        if (category.parentId() == null)
            throw new NoSuchElementException("Category has no parent category");

        return findById(category.parentId());
    }

    @Override
    public List<Category> findAll() {
        String query = """
                SELECT id, name, parent_id
                FROM category
                ORDER BY id
                """;

        return jdbcTemplate.query(query, categoryMapper);
    }

    @Override
    public List<Category> findByParentId(Long parentId) {
        if (parentId == null) return findRootCategories();

        String query = """
                SELECT id, name, parent_id
                FROM category
                WHERE parent_id = ?
                ORDER BY id
                """;

        return jdbcTemplate.query(query, categoryMapper, parentId);
    }

    @Override
    public List<Category> findRootCategories() {
        String query = """
                SELECT id, name, parent_id
                FROM category
                WHERE parent_id IS NULL
                ORDER BY id
                """;

        return jdbcTemplate.query(query, categoryMapper);
    }

    @Override
    public void update(Category category) {
        if (category == null)
            throw new IllegalArgumentException("Updated category cannot be null");

        if (category.id() == null || category.id().equals(0L))
            throw new IllegalArgumentException("Updated category must have an id");

        if (category.id().equals(category.parentId()))
            throw new IllegalArgumentException("Category cannot be its own parent");


        String query = """
                UPDATE category
                SET name = ?, parent_id = ?
                WHERE id = ?
                """;

        int rowsAffected = jdbcTemplate.update(
                query,
                category.name(),
                category.parentId(),
                category.id()
        );

        if (rowsAffected == 0)
            throw new NoSuchElementException("Category with id: " + category.id() + " not found");
    }

    @Override
    @Transactional
    public void delete(Long id) {
        String childrenQuery = """
                SELECT COUNT(*)
                FROM category
                WHERE parent_id = ?
                """;

        Integer childrenCount = jdbcTemplate.queryForObject(childrenQuery, Integer.class, id);

        if (childrenCount != null && childrenCount > 0)
            throw new IllegalStateException("Cannot delete category with subcategories");

        String deleteQuery = """
                DELETE FROM category
                WHERE id = ?
                """;

        int rowsAffected = jdbcTemplate.update(deleteQuery, id);

        if (rowsAffected == 0)
            throw new NoSuchElementException("Category with id: " + id + " not found");
    }
}