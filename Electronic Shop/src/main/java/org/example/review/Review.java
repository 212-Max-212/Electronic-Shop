package org.example.review;

import java.time.LocalDate;

public record Review(
        Long id,
        Long productId,
        Long userId,
        Long parentId,
        String text,
        Integer rating,
        LocalDate publishedAt
) {
}
