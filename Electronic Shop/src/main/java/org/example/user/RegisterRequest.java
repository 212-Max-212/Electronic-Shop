package org.example.user;

import java.time.LocalDate;

public record RegisterRequest(
        String firstName,
        String lastName,
        String email,
        String password,
        String phoneNumber,
        LocalDate birthDate
) {
}
