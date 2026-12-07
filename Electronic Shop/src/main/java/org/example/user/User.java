package org.example.user;

import lombok.With;

import java.time.LocalDate;

@With
public record User(
        Long id,
        String firstName,
        String lastName,
        String email,
        String passwordHash,
        Role role,
        String phoneNumber,
        boolean active,
        LocalDate birthDate
) {
    public enum Role {
        CUSTOMER,
        SELLER,
        ADMIN
    }
}
