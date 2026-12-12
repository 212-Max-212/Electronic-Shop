package org.example.review;

import org.example.rest.RestClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RestReviewDaoTest {

    private RestClient restClient;
    private RestReviewDao reviewDao;

    private final Review review = new Review(
            1L,
            10L,
            20L,
            null,
            "Great product",
            5,
            LocalDate.of(2026, 1, 1)
    );

    @BeforeEach
    void setUp() {
        restClient = mock(RestClient.class);
        reviewDao = new RestReviewDao(restClient);
    }

    @Test
    void createSendsPostRequest() {
        when(restClient.post("/products/10/reviews", review, Review.class)).thenReturn(review);
        Review result = reviewDao.create(review);

        assertEquals(review, result);
        verify(restClient).post("/products/10/reviews", review, Review.class);
    }

    @Test
    void createUsesProductIdFromReview() {
        Review anotherReview = new Review(null, 25L, 30L, null, "Good", 4, null);

        when(restClient.post("/products/25/reviews", anotherReview, Review.class)).thenReturn(anotherReview);
        Review result = reviewDao.create(anotherReview);

        assertEquals(25L, result.productId());
        verify(restClient).post("/products/25/reviews", anotherReview, Review.class);
    }

    @Test
    void findByProductIdReturnsReviews() {
        List<Review> reviews = List.of(review);

        when(restClient.getList("/products/10/reviews", Review.class)).thenReturn(reviews);
        List<Review> result = reviewDao.findByProductId(10L);

        assertEquals(reviews, result);
        verify(restClient).getList("/products/10/reviews", Review.class);
    }

    @Test
    void findByProductIdReturnsEmptyList() {
        when(restClient.getList("/products/10/reviews", Review.class)).thenReturn(List.of());
        List<Review> result = reviewDao.findByProductId(10L);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void deleteSendsDeleteRequest() {
        reviewDao.delete(1L);
        verify(restClient).delete("/reviews/1");
    }

    @Test
    void deletePropagatesRestClientException() {
        doThrow(new RuntimeException("HTTP error")).when(restClient).delete("/reviews/1");
        assertThrows(RuntimeException.class, () -> reviewDao.delete(1L));
    }
}
