package org.example.user;

import lombok.Getter;

@Getter
public class UserSession {

    private User currentUser;

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public void login(User user) {
        if (user == null)
            throw new IllegalArgumentException("User cannot be null");

        this.currentUser = user;
    }

    public void logout() {
        currentUser = null;
    }

    public boolean hasRole(User.Role role) {
        return currentUser != null && currentUser.role() == role;
    }
}
