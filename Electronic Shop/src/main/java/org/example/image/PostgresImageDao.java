package org.example.image;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.nio.file.Path;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Repository
public class PostgresImageDao implements ImageDao {

    private final JdbcTemplate jdbcTemplate;

    public PostgresImageDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Image> rowMapper = (rs, rowNum) -> new Image(
            rs.getLong("product_id"),
            rs.getString("path"),
            rs.getInt("sort_order")
    );

    @Override
    public List<Image> findByProductId(Long productId) {
        String sql = "SELECT product_id, path, sort_order FROM product_image WHERE product_id = ? ORDER BY sort_order";
        return jdbcTemplate.query(sql, rowMapper, productId);
    }

    @Override
    public Optional<Image> findMainByProductId(Long productId) {
        String sql = "SELECT product_id, path, sort_order FROM product_image WHERE product_id = ? AND sort_order = 0";
        return jdbcTemplate.query(sql, rowMapper, productId).stream().findFirst();
    }

    @Override
    public void save(Image img) {
        if (img.sortOrder() < 0)
            throw new IllegalArgumentException("Sort order cannot be negative");
        if (img.path() == null || img.path().isBlank())
            throw new IllegalArgumentException("Image path cannot be blank");

        Path path = Path.of(img.path()).normalize();
        if (path.isAbsolute() || path.startsWith(".."))
            throw new IllegalArgumentException("Image path must be relative to the image directory");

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
        int deleted = jdbcTemplate.update(sql, productId, sortOrder);

        if (deleted == 0)
            throw new NoSuchElementException("Image " + sortOrder + " of product " + productId + " not found");
    }
}