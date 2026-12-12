package org.example.product;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;

@Repository
public class PostgresProductDao implements ProductDao {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Product> productRowMapper = (rs, rowNum) ->
            new Product(
                    rs.getLong("id"),
                    rs.getString("name"),
                    rs.getString("model"),
                    rs.getString("description"),
                    rs.getBigDecimal("price"),
                    rs.getInt("stock"),
                    rs.getString("specs"),
                    rs.getObject("brand_id", Long.class),
                    rs.getObject("category_id", Long.class),
                    rs.getBoolean("active"),
                    rs.getTimestamp("created_at").toInstant()
            );

    public PostgresProductDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Product create(Product product) {
        if (product == null)
            throw new IllegalArgumentException("Product cannot be null");

        validate(product);

        // PostgreSQL casts the supplied JSON text to JSONB and generates id/created_at.
        String sql = """
                INSERT INTO product
                    (name, model, description, price, stock, specs,
                     brand_id, category_id, active)
                VALUES (?, ?, ?, ?, ?, ?::jsonb, ?, ?, ?)
                RETURNING *
                """;

        return jdbcTemplate.queryForObject(
                sql,
                productRowMapper,
                product.name(),
                product.model(),
                product.description(),
                product.price(),
                product.stock(),
                product.specs(),
                product.brandId(),
                product.categoryId(),
                product.active()
        );
    }

    private void validate(Product p) {
        if (p.name() == null || p.name().isBlank())
            throw new IllegalArgumentException("Product name cannot be blank");
        if (p.price() == null || p.price().signum() < 0)
            throw new IllegalArgumentException("Price must be non-negative");
        if (p.stock() < 0)
            throw new IllegalArgumentException("Stock cannot be negative");
    }

    private void changeActiveStatus(Long id, boolean active) {
        if (id == null)
            throw new IllegalArgumentException("Product ID cannot be null");

        String sql = """
                UPDATE product
                SET active = ?
                WHERE id = ?
                """;

        int updated = jdbcTemplate.update(sql, active, id);

        if (updated == 0)
            throw new NoSuchElementException("Product not found: " + id);
    }

    private Product findOne(String sql, Object parameter) {
        List<Product> result = jdbcTemplate.query(sql, productRowMapper, parameter);
        if (result.isEmpty())
            throw new NoSuchElementException("Product not found: " + parameter);

        return result.getFirst();
    }

    @Override
    public Product findById(Long id) {
        String sql = "SELECT * FROM product WHERE id = ?";
        return findOne(sql, id);
    }

    @Override
    public Product findByName(String name) {
        String sql = "SELECT * FROM product WHERE name = ?";
        return findOne(sql, name);
    }

    @Override
    public List<Product> findByCategory(Long categoryId) {
        String sql = """
                SELECT * FROM product
                WHERE category_id = ?
                ORDER BY name
                """;
        return jdbcTemplate.query(sql, productRowMapper, categoryId);
    }

    @Override
    public List<Product> findByBrand(Long brandId) {
        String sql = """
                SELECT * FROM product
                WHERE brand_id = ?
                ORDER BY name
                """;
        return jdbcTemplate.query(sql, productRowMapper, brandId);
    }

    @Override
    public List<Product> findAllAvailable() {
        String sql = """
                SELECT * FROM product
                WHERE active = TRUE AND stock > 0
                ORDER BY name
                """;
        return jdbcTemplate.query(sql, productRowMapper);
    }

    @Override
    public List<Product> findInPriceRange(BigDecimal lowerPrice, BigDecimal upperPrice) {
        if (lowerPrice == null || upperPrice == null)
            throw new IllegalArgumentException("Price range bounds cannot be null");
        if (lowerPrice.compareTo(upperPrice) > 0)
            throw new IllegalArgumentException("Lower price is greater than upper price");

        String sql = """
                SELECT * FROM product
                WHERE price BETWEEN ? AND ?
                ORDER BY price
                """;
        return jdbcTemplate.query(sql, productRowMapper, lowerPrice, upperPrice);
    }

    @Override
    public List<Product> findAll(int limit, int offset) {
        if (limit < 1 || limit > 100)
            throw new IllegalArgumentException("Limit must be between 1 and 100");
        if (offset < 0)
            throw new IllegalArgumentException("Offset cannot be negative");

        String sql = """
                SELECT *
                FROM product
                ORDER BY id
                LIMIT ? OFFSET ?
                """;

        return jdbcTemplate.query(sql, productRowMapper, limit, offset);
    }

    @Override
    public void decreaseStock(Long productId, int quantity) {
        String sql = "UPDATE product SET stock = stock - ? WHERE id = ? AND active AND stock >= ?";
        int updated = jdbcTemplate.update(sql, quantity, productId, quantity);

        if (updated == 0)
            throw new IllegalStateException("Not enough stock for product: " + productId);
    }

    @Override
    public void increaseStock(Long productId, int quantity) {
        jdbcTemplate.update("UPDATE product SET stock = stock + ? WHERE id = ?", quantity, productId);
    }

    @Override
    public long countAll() {
        String sql = "SELECT COUNT(*) FROM product";

        Long count = jdbcTemplate.queryForObject(sql, Long.class);
        return count == null ? 0 : count;
    }

    @Override
    @Transactional
    public void update(Product product) {
        if (product == null || product.id() == null)
            throw new IllegalArgumentException("Updated product must have an id");

        validate(product);

        String sql = """
                UPDATE product
                SET name = ?,
                    model = ?,
                    description = ?,
                    price = ?,
                    stock = ?,
                    specs = ?::jsonb,
                    brand_id = ?,
                    category_id = ?,
                    active = ?
                WHERE id = ?
                """;
        int updated = jdbcTemplate.update(
                sql,
                product.name(),
                product.model(),
                product.description(),
                product.price(),
                product.stock(),
                product.specs(),
                product.brandId(),
                product.categoryId(),
                product.active(),
                product.id()
        );

        if (updated == 0)
            throw new NoSuchElementException("Product not found: " + product.id());
    }

    @Override
    public void deactivate(Long id) {
        changeActiveStatus(id, false);
    }

    @Override
    public void reactivate(Long id) {
        changeActiveStatus(id, true);
    }
}
