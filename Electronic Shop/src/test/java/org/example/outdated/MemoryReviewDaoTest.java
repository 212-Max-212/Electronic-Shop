package org.example.outdated;

import org.example.review.Review;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class MemoryReviewDaoTest {

    private MemoryReviewDao dao;

    private final LocalDate publishedAt = LocalDate.parse("2026-01-01");

    @BeforeEach
    void setUp() {
        dao = new MemoryReviewDao();
    }

    private Review createReview(Long productId, Long userId, Long parentId, String text, Integer rating, LocalDate publishedAt) {
        return new Review(null, productId, userId, parentId, text, rating, publishedAt);
    }

    private Review addReview(Long productId, Long userId, Long parentId, String text, Integer rating) {
        return dao.create(createReview(productId, userId, parentId, text, rating, publishedAt));
    }

    // create

    @Test
    void createAssignsId() {
        Review created = addReview(1L, 1L, null, "Good product", 5);
        assertEquals(1L, created.id());
    }

    @Test
    void createIncrementsId() {
        Review first = addReview(1L, 1L, null, "Good product", 5);
        Review second = addReview(1L, 2L, null, "Nice product", 4);

        assertEquals(1L, first.id());
        assertEquals(2L, second.id());
    }

    @Test
    void createPreservesReviewData() {
        Review review = createReview(1L, 2L, null, "Good product", 5, publishedAt);
        Review created = dao.create(review);

        assertEquals(review.productId(), created.productId());
        assertEquals(review.userId(), created.userId());
        assertEquals(review.parentId(), created.parentId());
        assertEquals(review.text(), created.text());
        assertEquals(review.rating(), created.rating());
        assertEquals(review.publishedAt(), created.publishedAt());
    }

    @Test
    void createSupportsRepliesWithoutRating() {
        Review reply = addReview(1L, 2L, 1L, "I agree", null);

        assertEquals(1L, reply.parentId());
        assertNull(reply.rating());
    }

    // findByProductId

    @Test
    void findByProductIdReturnsMatchingReviews() {
        addReview(1L, 1L, null, "Good product", 5);
        addReview(2L, 2L, null, "Bad product", 2);

        var result = dao.findByProductId(1L);

        assertEquals(1, result.size());
        assertEquals("Good product", result.get(0).text());
    }

    @Test
    void findByProductIdReturnsAllReviewsForProduct() {
        addReview(1L, 1L, null, "Good product", 5);
        addReview(1L, 2L, null, "Nice product", 4);
        addReview(2L, 3L, null, "Bad product", 2);

        assertEquals(2, dao.findByProductId(1L).size());
    }

    @Test
    void findByProductIdReturnsEmptyListWhenThereAreNoMatches() {
        addReview(1L, 1L, null, "Good product", 5);

        assertTrue(dao.findByProductId(2L).isEmpty());
    }

    @Test
    void findByProductIdReturnsReviewsSortedByPublishedAt() {
        LocalDate earlier = publishedAt.minusDays(1);
        LocalDate later = publishedAt.plusDays(1);

        dao.create(createReview(1L, 1L, null, "Later", 5, later));
        dao.create(createReview(1L, 2L, null, "Earlier", 4, earlier));
        dao.create(createReview(1L, 3L, null, "Current", 3, publishedAt));

        var result = dao.findByProductId(1L);

        assertEquals("Earlier", result.get(0).text());
        assertEquals("Current", result.get(1).text());
        assertEquals("Later", result.get(2).text());
    }

    @Test
    void findByProductIdReturnsEmptyListWhenThereAreNoReviews() {
        assertTrue(dao.findByProductId(1L).isEmpty());
    }

    // delete

    @Test
    void deleteRemovesReview() {
        Review created = addReview(1L, 1L, null, "Good product", 5);

        dao.delete(created.id());
        assertTrue(dao.findByProductId(1L).isEmpty());
    }

    @Test
    void deleteThrowsWhenReviewDoesNotExist() {
        assertThrows(NoSuchElementException.class, () -> dao.delete(100L));
    }

    @Test
    void deleteThrowsWhenIdIsNull() {
        assertThrows(NoSuchElementException.class, () -> dao.delete(null));
    }
}
