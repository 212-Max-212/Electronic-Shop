package org.example.user;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserSessionTest {

    private UserSession session;
    private User user;

    @BeforeEach
    void setUp() {
        session = new UserSession();

        user = new User(
                1L,
                "Max",
                "Demydov",
                "max@example.com",
                "passwordHash",
                User.Role.USER,
                "+421900123456",
                true,
                null
        );
    }

    @Test
    void newSessionShouldNotBeLoggedIn() {
        assertFalse(session.isLoggedIn());
        assertNull(session.getCurrentUser());
    }

    @Test
    void loginShouldSetCurrentUser() {
        session.login(user);

        assertTrue(session.isLoggedIn());
        assertEquals(user, session.getCurrentUser());
    }

    @Test
    void loginShouldRejectNullUser() {
        assertThrows(IllegalArgumentException.class, () -> session.login(null));
        assertFalse(session.isLoggedIn());
    }

    @Test
    void logoutShouldClearCurrentUser() {
        session.login(user);

        session.logout();

        assertFalse(session.isLoggedIn());
        assertNull(session.getCurrentUser());
    }

    @Test
    void hasRoleShouldReturnTrueForMatchingRole() {
        session.login(user);

        assertTrue(session.hasRole(User.Role.USER));
    }

    @Test
    void hasRoleShouldReturnFalseForDifferentRole() {
        session.login(user);

        assertFalse(session.hasRole(User.Role.ADMIN));
    }

    @Test
    void hasRoleShouldReturnFalseWhenNotLoggedIn() {
        assertFalse(session.hasRole(User.Role.USER));
        assertFalse(session.hasRole(User.Role.ADMIN));
    }

    @Test
    void loginShouldReplacePreviousUser() {
        session.login(user);

        User admin = user.withRole(User.Role.ADMIN);
        session.login(admin);

        assertEquals(admin, session.getCurrentUser());
        assertTrue(session.hasRole(User.Role.ADMIN));
        assertFalse(session.hasRole(User.Role.USER));
    }
}
