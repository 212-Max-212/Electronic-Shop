package org.example.user;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtil {

    private PasswordUtil() {
    }

    public static String hash(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt(12));
    }

    public static boolean verify(String password, String hash) {
        if (password == null || hash == null) return false;

        try {
            return BCrypt.checkpw(password, hash.trim());
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
