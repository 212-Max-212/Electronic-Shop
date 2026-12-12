package org.example.user;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class UserResponseTest {

    private User createUser() {
        return new User(
                1L,
                "Max",
                "Demydov",
                "max@example.com",
                "passwordHash",
                User.Role.USER,
                "+421900123456",
                true,
                LocalDate.of(2005, 10, 15)
        );
    }

    @Test
    void fromShouldCopyUserData() {
        User user = createUser();

        UserResponse response = UserResponse.from(user);

        assertEquals(user.id(), response.id());
        assertEquals(user.firstName(), response.firstName());
        assertEquals(user.lastName(), response.lastName());
        assertEquals(user.email(), response.email());
        assertEquals(user.role(), response.role());
        assertEquals(user.phoneNumber(), response.phoneNumber());
        assertEquals(user.active(), response.active());
        assertEquals(user.birthDate(), response.birthDate());
    }

    @Test
    void fromShouldNotExposePasswordHash() {
        UserResponse response = UserResponse.from(createUser());

        assertFalse(response.toString().contains("passwordHash"));
    }

    @Test
    void toUserShouldRestoreUserDataWithoutPasswordHash() {
        User user = createUser();

        UserResponse response = UserResponse.from(user);
        User restored = response.toUser();

        assertEquals(user.id(), restored.id());
        assertEquals(user.firstName(), restored.firstName());
        assertEquals(user.lastName(), restored.lastName());
        assertEquals(user.email(), restored.email());
        assertNull(restored.passwordHash());
        assertEquals(user.role(), restored.role());
        assertEquals(user.phoneNumber(), restored.phoneNumber());
        assertEquals(user.active(), restored.active());
        assertEquals(user.birthDate(), restored.birthDate());
    }
}
