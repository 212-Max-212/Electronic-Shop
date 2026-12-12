package org.example.user;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordUtilTest {

    @Test
    void hashShouldGenerateNonNullHash() {
        String hash = PasswordUtil.hash("password123");

        assertNotNull(hash);
        assertFalse(hash.isBlank());
    }

    @Test
    void hashShouldGenerateBCryptHash() {
        String hash = PasswordUtil.hash("password123");
        assertTrue(hash.startsWith("$2a$") || hash.startsWith("$2b$") || hash.startsWith("$2y$"));
    }

    @Test
    void hashShouldGenerateDifferentHashesForSamePassword() {
        String firstHash = PasswordUtil.hash("password123");
        String secondHash = PasswordUtil.hash("password123");

        assertNotEquals(firstHash, secondHash);
    }

    @Test
    void verifyShouldAcceptCorrectPassword() {
        String hash = PasswordUtil.hash("password123");
        assertTrue(PasswordUtil.verify("password123", hash));
    }

    @Test
    void verifyShouldRejectIncorrectPassword() {
        String hash = PasswordUtil.hash("password123");
        assertFalse(PasswordUtil.verify("wrongPassword", hash));
    }

    @Test
    void verifyShouldRejectNullPassword() {
        String hash = PasswordUtil.hash("password123");
        assertFalse(PasswordUtil.verify(null, hash));
    }

    @Test
    void verifyShouldRejectNullHash() {
        assertFalse(PasswordUtil.verify("password123", null));
    }

    @Test
    void verifyShouldRejectInvalidHash() {
        assertFalse(PasswordUtil.verify("password123", "invalid-hash"));
    }

    @Test
    void verifyShouldAcceptHashWithSurroundingSpaces() {
        String hash = PasswordUtil.hash("password123");
        assertTrue(PasswordUtil.verify("password123", "  " + hash + "  "));
    }
}
