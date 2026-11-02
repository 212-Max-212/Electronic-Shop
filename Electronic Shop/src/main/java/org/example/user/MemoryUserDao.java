package org.example.user;

import java.util.*;

public class MemoryUserDao implements UserDao {

    private final Map<Long, User> users = new HashMap<>();
    private long sequence = 0;

    @Override
    public User create(User u) {
        if (u.id() != null && u.id() != 0) throw new IllegalArgumentException("User already exists");

        User created = u.withId(++sequence);
        users.put(created.id(), created);
        return created;
    }

    @Override
    public User findById(Long id) {
        User user = users.get(id);
        if (user == null) throw new NoSuchElementException("Product with id: " + id + " not found");

        return user;
    }

    @Override
    public User findByFirstName(String name) {
        User user = users.values()
                .stream()
                .filter(u -> u.firstName().equals(name))
                .findFirst()
                .orElse(null);

        if (user == null) throw new NoSuchElementException("User with first name: " + name + " not found");
        return user;
    }

    @Override
    public User findByLastName(String name) {
        User user = users.values()
                .stream()
                .filter(u -> u.lastName().equals(name))
                .findFirst()
                .orElse(null);

        if (user == null) throw new NoSuchElementException("User with last name: " + name + " not found");
        return user;
    }

    @Override
    public User findByEmail(String email) {
        User user = users.values()
                .stream()
                .filter(u -> u.email().equals(email))
                .findFirst()
                .orElse(null);

        if (user == null) throw new NoSuchElementException("User with email: " + email + " not found");
        return user;
    }

    @Override
    public List<User> findAll() {
        return List.copyOf(users.values());
    }

    @Override
    public void update(User u) {
        if (u.id() == null || !users.containsKey(u.id())) throw new NoSuchElementException("User does not exists");
        users.put(u.id(), u);
    }

    @Override
    public void deactivate(Long id) {
        if (id == null || !users.containsKey(id)) return;
        users.computeIfPresent(id, (key, user) -> user.withActive(false));
    }

    @Override
    public void reactivate(Long id) {
        if (id == null || !users.containsKey(id)) throw new IllegalArgumentException("User does not exists");
        users.computeIfPresent(id, (key, user) -> user.withActive(true));
    }
}
