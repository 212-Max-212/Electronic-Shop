package org.example.image;

public record Image(
        Long productId,
        String path,
        int sortOrder
) {
}