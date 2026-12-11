package org.example.user;

import org.example.rest.RestClient;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class RestUserDao implements UserDao {

    private final RestClient restClient;

    public RestUserDao(RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public User create(User user) {
        throw new UnsupportedOperationException("Use the registration endpoint to create users");
    }

    @Override
    public User findById(Long id) {
        return restClient.get("/users/" + id, UserResponse.class).toUser();
    }

    @Override
    public User findByEmail(String email) {
        if (email == null || email.isBlank())
            throw new IllegalArgumentException("Email cannot be empty");

        String encodedEmail = URLEncoder.encode(email.trim(), StandardCharsets.UTF_8);

        return restClient.get("/users/by-email?email=" + encodedEmail, UserResponse.class).toUser();
    }

    @Override
    public List<User> findAll() {
        return restClient
                .getList("/users", UserResponse.class)
                .stream()
                .map(UserResponse::toUser)
                .toList();
    }

    @Override
    public void update(User user) {
        if (user == null || user.id() == null)
            throw new IllegalArgumentException("User and user ID cannot be null");

        restClient.put("/users/" + user.id(), user);
    }

    @Override
    public void deactivate(Long id) {
        restClient.patch("/users/" + id + "/deactivate", null);
    }

    @Override
    public void reactivate(Long id) {
        restClient.patch("/users/" + id + "/reactivate", null);
    }
}
