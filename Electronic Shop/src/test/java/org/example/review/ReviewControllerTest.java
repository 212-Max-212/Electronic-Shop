package org.example.review;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ReviewControllerTest {

    private ReviewDao reviewDao;
    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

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
        reviewDao = mock(ReviewDao.class);

        mockMvc = MockMvcBuilders
                .standaloneSetup(new ReviewController(reviewDao))
                .build();

        objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule());
    }

    @Test
    void createReturnsCreatedReview() throws Exception {
        Review request = new Review(null, 10L, 20L, null, "Great product", 5, null);
        when(reviewDao.create(request)).thenReturn(review);

        mockMvc.perform(post("/products/10/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.productId").value(10))
                .andExpect(jsonPath("$.userId").value(20))
                .andExpect(jsonPath("$.text").value("Great product"))
                .andExpect(jsonPath("$.rating").value(5));

        verify(reviewDao).create(request);
    }

    @Test
    void createReturnsBadRequestWhenProductIdsDoNotMatch() throws Exception {
        Review request = new Review(null, 20L, 30L, null, "Review", 4, null);

        mockMvc.perform(post("/products/10/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(reviewDao);
    }

    @Test
    void findByProductIdReturnsReviews() throws Exception {
        when(reviewDao.findByProductId(10L)).thenReturn(List.of(review));

        mockMvc.perform(get("/products/10/reviews"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].productId").value(10))
                .andExpect(jsonPath("$[0].text").value("Great product"));

        verify(reviewDao).findByProductId(10L);
    }

    @Test
    void findByProductIdReturnsEmptyList() throws Exception {
        when(reviewDao.findByProductId(10L)).thenReturn(List.of());

        mockMvc.perform(get("/products/10/reviews"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void deleteReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/reviews/1")).andExpect(status().isNoContent());
        verify(reviewDao).delete(1L);
    }

    @Test
    void deleteReturnsNotFoundWhenReviewDoesNotExist() throws Exception {
        doThrow(new NoSuchElementException("Review not found")).when(reviewDao).delete(999L);

        mockMvc.perform(delete("/reviews/999")).andExpect(status().isNotFound());
        verify(reviewDao).delete(999L);
    }
}
