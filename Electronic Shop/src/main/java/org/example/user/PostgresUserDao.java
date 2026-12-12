package org.example.user;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;

@Repository
public class PostgresUserDao implements UserDao {

    private final JdbcTemplate jdbcTemplate;

    public PostgresUserDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<User> userRowMapper = (rs, rowNum) ->
            new User(
                    rs.getLong("id"),
                    rs.getString("first_name"),
                    rs.getString("last_name"),
                    rs.getString("email"),
                    rs.getString("password_hash"),
                    User.Role.valueOf(rs.getString("role_name")),
                    rs.getString("phone"),
                    rs.getBoolean("active"),
                    rs.getObject("birth_date", java.time.LocalDate.class)
            );

    private String normalizeEmail(String email) {
        if (email == null || email.isBlank())
            throw new IllegalArgumentException("Email cannot be empty");

        return email.trim().toLowerCase(Locale.ROOT);
    }

    private Long getRoleId(User.Role role) {
        if (role == null)
            throw new IllegalArgumentException("User role cannot be null");

        try {
            String sql = "SELECT id FROM roles WHERE role_name = ?";
            return jdbcTemplate.queryForObject(sql, Long.class, role.name());
        } catch (EmptyResultDataAccessException e) {
            throw new NoSuchElementException("Role not found: " + role);
        }
    }

    private void setActive(Long id, boolean active) {
        if (id == null)
            throw new IllegalArgumentException("User ID cannot be null");

        String sql = "UPDATE users SET active = ? WHERE id = ?";

        int updated = jdbcTemplate.update(sql, active, id);
        if (updated == 0)
            throw new NoSuchElementException("User with id: " + id + " not found");
    }

    @Override
    @Transactional
    public User create(User user) {
        if (user == null)
            throw new IllegalArgumentException("User cannot be null");
        if (user.id() != null && user.id() != 0L)
            throw new IllegalArgumentException("User already exists");


        Long roleId = getRoleId(user.role());
        String email = normalizeEmail(user.email());

        String sql = """
                INSERT INTO users (
                    first_name,
                    last_name,
                    email,
                    password_hash,
                    role_id,
                    phone,
                    active,
                    birth_date
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                RETURNING id
                """;

        Long id = jdbcTemplate.queryForObject(
                sql,
                Long.class,
                user.firstName(),
                user.lastName(),
                email,
                user.passwordHash(),
                roleId,
                user.phoneNumber(),
                user.active(),
                user.birthDate()
        );

        return findById(id);
    }

    @Override
    public User findById(Long id) {
        if (id == null)
            throw new IllegalArgumentException("User ID cannot be null");

        String sql = """
                SELECT u.id,
                       u.first_name,
                       u.last_name,
                       u.email,
                       u.password_hash,
                       r.role_name,
                       u.phone,
                       u.active,
                       u.birth_date
                FROM users u
                JOIN roles r ON r.id = u.role_id
                WHERE u.id = ?
                """;

        return jdbcTemplate
                .query(sql, userRowMapper, id)
                .stream()
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("User with id: " + id + " not found"));
    }

    @Override
    public User findByEmail(String email) {
        String normalizedEmail = normalizeEmail(email);

        String sql = """
                SELECT u.id,
                       u.first_name,
                       u.last_name,
                       u.email,
                       u.password_hash,
                       r.role_name,
                       u.phone,
                       u.active,
                       u.birth_date
                FROM users u
                JOIN roles r ON r.id = u.role_id
                WHERE u.email = ?
                """;

        return jdbcTemplate
                .query(sql, userRowMapper, normalizedEmail)
                .stream()
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("User with email: " + normalizedEmail + " not found"));
    }

    @Override
    public List<User> findAll() {
        String sql = """
                SELECT u.id,
                       u.first_name,
                       u.last_name,
                       u.email,
                       u.password_hash,
                       r.role_name,
                       u.phone,
                       u.active,
                       u.birth_date
                FROM users u
                JOIN roles r ON r.id = u.role_id
                ORDER BY u.id
                """;

        return jdbcTemplate.query(sql, userRowMapper);
    }

    @Override
    @Transactional
    public void update(User user) {
        if (user == null || user.id() == null)
            throw new IllegalArgumentException("User and user ID cannot be null");
        if (user.firstName() == null || user.firstName().isBlank() || user.lastName() == null || user.lastName().isBlank())
            throw new IllegalArgumentException("First and last name are required");

        String email = normalizeEmail(user.email());

        String sql = """
                UPDATE users
                SET first_name = ?,
                    last_name = ?,
                    email = ?,
                    phone = ?,
                    birth_date = ?
                WHERE id = ?
                """;

        int updated = jdbcTemplate.update(
                sql,
                user.firstName(),
                user.lastName(),
                email,
                user.phoneNumber(),
                user.birthDate(),
                user.id()
        );

        if (updated == 0)
            throw new NoSuchElementException("User with id: " + user.id() + " not found");
    }

    @Override
    public void deactivate(Long id) {
        setActive(id, false);
    }

    @Override
    public void reactivate(Long id) {
        setActive(id, true);
    }
}
