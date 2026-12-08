package org.example.orders.address;

import lombok.With;

@With
public record Address(
        Long id,
        Long userId,
        String street,
        String houseNumber,
        String city,
        String postalCode,
        String countryCode,
        boolean active
) {
}
