package org.example.review;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
class PostgresReviewDaoTest {

    @Container
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    private JdbcTemplate jdbcTemplate;
    private PostgresReviewDao reviewDao;

    @BeforeEach
    void setUp() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setDriverClassName("org.postgresql.Driver");
        dataSource.setUrl(postgres.getJdbcUrl());
        dataSource.setUsername(postgres.getUsername());
        dataSource.setPassword(postgres.getPassword());

        jdbcTemplate = new JdbcTemplate(dataSource);
        jdbcTemplate.execute("DROP TABLE IF EXISTS review");

        jdbcTemplate.execute("""
                CREATE TABLE review (
                    id BIGSERIAL PRIMARY KEY,
                    product_id BIGINT NOT NULL,
                    user_id BIGINT NOT NULL,
                    parent_id BIGINT,
                    text TEXT NOT NULL,
                    rating INTEGER,
                    published_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
                """);

        reviewDao = new PostgresReviewDao(jdbcTemplate);
    }

    @Test
    void createReturnsSavedReview() {
        Review review = new Review(null, 1L, 10L, null, "Great product", 5, null);
        Review result = reviewDao.create(review);

        assertNotNull(result.id());
        assertEquals(1L, result.productId());
        assertEquals(10L, result.userId());
        assertNull(result.parentId());
        assertEquals("Great product", result.text());
        assertEquals(5, result.rating());
        assertNotNull(result.publishedAt());
    }

    @Test
    void createSupportsNullRating() {
        Review review = new Review(null, 1L, 10L, null, "No rating", null, null);
        Review result = reviewDao.create(review);

        assertNull(result.rating());
        assertEquals("No rating", result.text());
    }

    @Test
    void createSupportsParentReview() {
        Review parent = reviewDao.create(new Review(null, 1L, 10L, null, "Parent", 5, null));
        Review reply = reviewDao.create(new Review(null, 1L, 11L, parent.id(), "Reply", null, null));

        assertEquals(parent.id(), reply.parentId());
        assertEquals(11L, reply.userId());
    }

    @Test
    void findByProductIdReturnsReviews() {
        reviewDao.create(new Review(null, 1L, 10L, null, "First", 5, null));
        reviewDao.create(new Review(null, 2L, 11L, null, "Other product", 4, null));
        reviewDao.create(new Review(null, 1L, 12L, null, "Second", 3, null));

        List<Review> result = reviewDao.findByProductId(1L);

        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(r -> r.productId().equals(1L)));
    }

    @Test
    void findByProductIdReturnsReviewsInAscendingOrder() {
        jdbcTemplate.update("""
                INSERT INTO review
                    (product_id, user_id, text, rating, published_at)
                VALUES
                    (1, 10, 'Later', 5, '2026-01-02 12:00:00'),
                    (1, 11, 'Earlier', 4, '2026-01-01 12:00:00')
                """);

        List<Review> result = reviewDao.findByProductId(1L);

        assertEquals(2, result.size());
        assertEquals("Earlier", result.get(0).text());
        assertEquals("Later", result.get(1).text());
    }

    @Test
    void findByProductIdReturnsEmptyListWhenNoReviewsExist() {
        List<Review> result = reviewDao.findByProductId(999L);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void deleteRemovesReview() {
        Review review = reviewDao.create(new Review(null, 1L, 10L, null, "To delete", 5, null));
        reviewDao.delete(review.id());

        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM review WHERE id = ?", Integer.class, review.id());
        assertEquals(0, count);
    }

    @Test
    void deleteThrowsWhenReviewDoesNotExist() {
        assertThrows(NoSuchElementException.class, () -> reviewDao.delete(999L));
    }
}
