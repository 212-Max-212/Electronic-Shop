
package org.example.category;

import org.example.database.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

public class PostgresCategoryDao implements CategoryDao {

    private Category mapCategory(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        String name = rs.getString("name");
        Long parentId = rs.getObject("parent_id", Long.class);

        return new Category(id, name, parentId);
    }

    @Override
    public void load(Category category) {
        throw new UnsupportedOperationException(
                "Loading is supported only by MemoryCategoryDao"
        );
    }

    @Override
    public Category create(Category category) {
        if (category == null) {
            throw new IllegalArgumentException("Category cannot be null");
        }

        if (category.id() != null && !category.id().equals(0L)) {
            throw new IllegalArgumentException(
                    "Created category cannot have id"
            );
        }

        String query = """
                INSERT INTO category (name, parent_id)
                VALUES (?, ?)
                RETURNING id
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setString(1, category.name());

            if (category.parentId() == null) {
                ps.setNull(2, Types.BIGINT);
            } else {
                ps.setLong(2, category.parentId());
            }

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Long newId = rs.getLong("id");
                    return findById(newId);
                }
            }

            throw new IllegalStateException("Category was not created");

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Error creating category", e
            );
        }
    }

    @Override
    public Category findById(Long id) {
        String query = """
                SELECT id, name, parent_id
                FROM category
                WHERE id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapCategory(rs);
                }
            }

            throw new NoSuchElementException(
                    "Category with id: " + id + " not found"
            );

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Error finding category by id", e
            );
        }
    }

    @Override
    public Category findByName(String name) {
        String query = """
                SELECT id, name, parent_id
                FROM category
                WHERE name = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setString(1, name);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapCategory(rs);
                }
            }

            throw new NoSuchElementException(
                    "Category " + name + " not found"
            );

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Error finding category by name", e
            );
        }
    }

    @Override
    public Category findParentCategory(Category category) {
        if (category.parentId() == null) {
            throw new NoSuchElementException(
                    "Category has no parent category"
            );
        }

        return findById(category.parentId());
    }

    @Override
    public List<Category> findAll() {
        String query = """
                SELECT id, name, parent_id
                FROM category
                ORDER BY id
                """;

        List<Category> categories = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                categories.add(mapCategory(rs));
            }

            return List.copyOf(categories);

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Error finding all categories", e
            );
        }
    }

    @Override
    public List<Category> findByParentId(Long parentId) {
        if (parentId == null) {
            return findRootCategories();
        }

        String query = """
                SELECT id, name, parent_id
                FROM category
                WHERE parent_id = ?
                ORDER BY id
                """;

        List<Category> categories = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setLong(1, parentId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    categories.add(mapCategory(rs));
                }
            }

            return List.copyOf(categories);

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Error finding subcategories", e
            );
        }
    }

    @Override
    public List<Category> findRootCategories() {
        String query = """
                SELECT id, name, parent_id
                FROM category
                WHERE parent_id IS NULL
                ORDER BY id
                """;

        List<Category> categories = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                categories.add(mapCategory(rs));
            }

            return List.copyOf(categories);

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Error finding root categories", e
            );
        }
    }

    @Override
    public void update(Category category) {
        if (category == null) {
            throw new IllegalArgumentException(
                    "Updated category cannot be null"
            );
        }

        if (category.id() == null || category.id().equals(0L)) {
            throw new IllegalArgumentException(
                    "Updated category must have an id"
            );
        }

        if (category.id().equals(category.parentId())) {
            throw new IllegalArgumentException(
                    "Category cannot be its own parent"
            );
        }

        String query = """
                UPDATE category
                SET name = ?, parent_id = ?
                WHERE id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setString(1, category.name());

            if (category.parentId() == null) {
                ps.setNull(2, Types.BIGINT);
            } else {
                ps.setLong(2, category.parentId());
            }

            ps.setLong(3, category.id());

            int rowsAffected = ps.executeUpdate();

            if (rowsAffected == 0) {
                throw new NoSuchElementException(
                        "Category with id: " + category.id() + " not found"
                );
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Error updating category", e
            );
        }
    }

    @Override
    public void delete(Long id) {
        String childrenQuery = """
                SELECT COUNT(*)
                FROM category
                WHERE parent_id = ?
                """;

        String deleteQuery = """
                DELETE FROM category
                WHERE id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection()) {

            try (PreparedStatement ps =
                         connection.prepareStatement(childrenQuery)) {

                ps.setLong(1, id);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new IllegalStateException(
                                "Cannot delete category with subcategories"
                        );
                    }
                }
            }

            try (PreparedStatement ps =
                         connection.prepareStatement(deleteQuery)) {

                ps.setLong(1, id);

                int rowsAffected = ps.executeUpdate();

                if (rowsAffected == 0) {
                    throw new NoSuchElementException(
                            "Category with id: " + id + " not found"
                    );
                }
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Error deleting category", e
            );
        }
    }
}
