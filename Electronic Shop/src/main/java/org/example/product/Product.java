package org.example.product;

import lombok.With;

import java.math.BigDecimal;
import java.time.Instant;

@With
public record Product(Long id,
                      String name,
                      String model,
                      String description,
                      BigDecimal price,
                      int stock,
                      String specs,
                      Long brandId,
                      Long categoryId,
                      boolean active,
                      Instant createdAt) {
}
