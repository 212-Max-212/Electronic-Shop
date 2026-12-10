package org.example.image;

public record image(
        Long productId,
        String path,
        int sortOrder
) {
}