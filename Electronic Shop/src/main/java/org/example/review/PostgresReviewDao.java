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

    @Override
    public Review create(Review review) {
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
