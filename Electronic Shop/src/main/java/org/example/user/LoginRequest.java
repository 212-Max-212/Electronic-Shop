package org.example.user;

public record LoginRequest(
        String email,
        String password
) {
}
