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

    public PostgresProductDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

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

    @Override
    public Product create(Product product) {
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

    @Override
    public Product findById(Long id) {
        String sql = "SELECT * FROM product WHERE id = ?";

        List<Product> products = jdbcTemplate.query(sql, productRowMapper, id);
        if (products.isEmpty()) throw new NoSuchElementException("Product not found: " + id);

        return products.getFirst();
    }

    @Override
    public Product findByName(String name) {
        String sql = "SELECT * FROM product WHERE name = ?";

        List<Product> products = jdbcTemplate.query(sql, productRowMapper, name);
        if (products.isEmpty()) throw new NoSuchElementException("Product not found: " + name);

        return products.getFirst();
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
        String sql = """
                SELECT * FROM product
                WHERE price BETWEEN ? AND ?
                ORDER BY price
                """;

        return jdbcTemplate.query(sql, productRowMapper, lowerPrice, upperPrice);
    }

    @Override
    public List<Product> findAll() {
        String sql = "SELECT * FROM product ORDER BY id";

        return jdbcTemplate.query(sql, productRowMapper);
    }

    @Override
    @Transactional
    public void update(Product product) {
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

        if (updated == 0) throw new NoSuchElementException("Product not found: " + product.id());
    }

    @Override
    public void deactivate(Long id) {
        changeActiveStatus(id, false);
    }

    @Override
    public void reactivate(Long id) {
        changeActiveStatus(id, true);
    }

    private void changeActiveStatus(Long id, boolean active) {
        String sql = """
                UPDATE product
                SET active = ?
                WHERE id = ?
                """;

        int updated = jdbcTemplate.update(sql, active, id);

        if (updated == 0) throw new NoSuchElementException("Product not found: " + id);
    }
}
