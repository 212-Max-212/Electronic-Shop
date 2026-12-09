package org.example.user;

import java.util.List;

public interface UserDao {

    User create(User u);

    User findById(Long id);

    User findByEmail(String email);

    List<User> findAll();

    void update(User u);

    void deactivate(Long id);

    void reactivate(Long id);
}
