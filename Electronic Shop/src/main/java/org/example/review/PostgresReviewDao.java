package org.example.review;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;
import java.util.NoSuchElementException;

@Repository
public class PostgresReviewDao implements ReviewDao {

    private final JdbcTemplate jdbcTemplate;

    public PostgresReviewDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Review> reviewRowMapper = (rs, rowNum) -> {
        Timestamp timestamp = rs.getTimestamp("published_at");

        int ratingValue = rs.getInt("rating");
        Integer rating = rs.wasNull() ? null : ratingValue;

        return new Review(
                rs.getLong("id"),
                rs.getLong("product_id"),
                rs.getLong("user_id"),
                rs.getObject("parent_id", Long.class),
                rs.getString("text"),
                rating,
                timestamp == null ? null : timestamp.toLocalDateTime().toLocalDate()
        );
    };

    private void validate(Review r) {
        if (r == null)
            throw new IllegalArgumentException("Review cannot be null");
        if (r.id() != null)
            throw new IllegalArgumentException("New review cannot already have an id");
        if (r.text() == null || r.text().isBlank())
            throw new IllegalArgumentException("Review text cannot be blank");
        if (r.rating() != null && (r.rating() < 1 || r.rating() > 5))
            throw new IllegalArgumentException("Rating must be between 1 and 5");

        if (r.parentId() != null) {
            Boolean sameProduct = jdbcTemplate.queryForObject(
                    "SELECT EXISTS (SELECT 1 FROM review WHERE id = ? AND product_id = ?)",
                    Boolean.class, r.parentId(), r.productId());

            if (!Boolean.TRUE.equals(sameProduct))
                throw new IllegalArgumentException("Parent review does not belong to this product");
        }
    }

    @Override
    public Review create(Review review) {
        validate(review);
        String sql = """
                INSERT INTO review (product_id, user_id, parent_id, text, rating)
                VALUES (?, ?, ?, ?, ?)
                RETURNING id, product_id, user_id, parent_id, text, rating, published_at
                """;

        return jdbcTemplate.queryForObject(
                sql,
                reviewRowMapper,
                review.productId(),
                review.userId(),
                review.parentId(),
                review.text(),
                review.rating()
        );
    }

    @Override
    public List<Review> findByProductId(Long productId) {
        String sql = """
                SELECT id, product_id, user_id, parent_id,
                       text, rating, published_at
                FROM review
                WHERE product_id = ?
                ORDER BY published_at ASC, id ASC
                """;

        return jdbcTemplate.query(sql, reviewRowMapper, productId);
    }

    @Override
    public void delete(Long id) {
        String sql = "DELETE FROM review WHERE id = ?";

        int deleted = jdbcTemplate.update(sql, id);

        if (deleted == 0)
            throw new NoSuchElementException("Review with id: " + id + " not found");
    }
}
