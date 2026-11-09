package org.example.brand;

import lombok.With;

@With
public record Brand(Long id,
                    String name) {
}
