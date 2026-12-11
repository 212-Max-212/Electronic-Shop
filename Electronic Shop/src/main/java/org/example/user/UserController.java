package org.example.user;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserDao userDao;

    public UserController(UserDao userDao) {
        this.userDao = userDao;
    }

    @PostMapping("/login")
    public UserResponse login(@RequestBody LoginRequest request) {
        User user;

        try {
            user = userDao.findByEmail(request.email().trim().toLowerCase());
        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }

        if (!user.active() || !PasswordUtil.verify(request.password(), user.passwordHash()))
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");

        return UserResponse.from(user);
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@RequestBody RegisterRequest request) {
        if (request.email() == null || request.email().isBlank()
                || request.password() == null || request.password().length() < 8
                || request.firstName() == null || request.firstName().isBlank()
                || request.lastName() == null || request.lastName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid registration data");
        }

        String email = request.email().trim().toLowerCase();

        try {
            userDao.findByEmail(email);
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        } catch (NoSuchElementException ignored) {
            // Email is available.
        }

        User user = new User(
                null,
                request.firstName().trim(),
                request.lastName().trim(),
                email,
                PasswordUtil.hash(request.password()),
                User.Role.USER,
                request.phoneNumber(),
                true,
                request.birthDate()
        );

        return UserResponse.from(userDao.create(user));
    }

    @GetMapping("/{id}")
    public UserResponse findById(@PathVariable Long id) {
        try {
            return UserResponse.from(userDao.findById(id));
        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    @GetMapping("/by-email")
    public UserResponse findByEmail(@RequestParam String email) {
        try {
            return UserResponse.from(userDao.findByEmail(email));
        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    @GetMapping
    public List<UserResponse> findAll() {
        return userDao.findAll()
                .stream()
                .map(UserResponse::from)
                .toList();
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void update(@PathVariable Long id, @RequestBody User user) {
        if (user == null || !id.equals(user.id()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User ID does not match request path");

        try {
            userDao.update(user);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    @PatchMapping("/{id}/deactivate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable Long id) {
        try {
            userDao.deactivate(id);
        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    @PatchMapping("/{id}/reactivate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reactivate(@PathVariable Long id) {
        try {
            userDao.reactivate(id);
        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }
}
