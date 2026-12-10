package org.example.image;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class PostgresImageDao implements imageDao {

    private final JdbcTemplate jdbcTemplate;

    public PostgresImageDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<image> rowMapper = (rs, rowNum) -> new image(
            rs.getLong("product_id"),
            rs.getString("path"),
            rs.getInt("sort_order")
    );

    @Override
    public List<image> findByProductId(Long productId) {
        String sql = "SELECT product_id, path, sort_order FROM product_image WHERE product_id = ? ORDER BY sort_order";
        return jdbcTemplate.query(sql, rowMapper, productId);
    }

    @Override
    public Optional<image> findMainByProductId(Long productId) {
        String sql = "SELECT product_id, path, sort_order FROM product_image WHERE product_id = ? AND sort_order = 0";
        return jdbcTemplate.query(sql, rowMapper, productId).stream().findFirst();
    }

    @Override
    public void save(image img) {
        String sql = """
                INSERT INTO product_image (product_id, path, sort_order)
                VALUES (?, ?, ?)
                ON CONFLICT (product_id, sort_order) DO UPDATE SET path = EXCLUDED.path
                """;
        jdbcTemplate.update(sql, img.productId(), img.path(), img.sortOrder());
    }

    @Override
    public void delete(Long productId, int sortOrder) {
        String sql = "DELETE FROM product_image WHERE product_id = ? AND sort_order = ?";
        jdbcTemplate.update(sql, productId, sortOrder);
    }
}