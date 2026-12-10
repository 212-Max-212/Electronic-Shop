package org.example.user;

import java.time.LocalDate;

public record UserResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        User.Role role,
        String phoneNumber,
        boolean active,
        LocalDate birthDate
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.id(),
                user.firstName(),
                user.lastName(),
                user.email(),
                user.role(),
                user.phoneNumber(),
                user.active(),
                user.birthDate()
        );
    }

    public User toUser() {
        return new User(
                id,
                firstName,
                lastName,
                email,
                null,
                role,
                phoneNumber,
                active,
                birthDate
        );
    }
}
