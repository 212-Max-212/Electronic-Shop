package org.example.category;

import lombok.With;

@With
public record Category(Long id,
                       String name,
                       Long parentId) {
}
