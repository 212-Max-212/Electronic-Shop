package org.example.user;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
class PostgresUserDaoTest {

    @Container
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("test_db")
            .withUsername("test")
            .withPassword("test");

    private PostgresUserDao userDao;

    private static final String PASSWORD_HASH = "$2a$12$" + "a".repeat(53);

    @BeforeEach
    void setUp() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();

        dataSource.setDriverClassName("org.postgresql.Driver");
        dataSource.setUrl(postgres.getJdbcUrl());
        dataSource.setUsername(postgres.getUsername());
        dataSource.setPassword(postgres.getPassword());

        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        userDao = new PostgresUserDao(jdbcTemplate);

        jdbcTemplate.execute("DROP TABLE IF EXISTS users CASCADE");
        jdbcTemplate.execute("DROP TABLE IF EXISTS roles CASCADE");

        jdbcTemplate.execute("""
                CREATE TABLE roles (
                    id BIGSERIAL PRIMARY KEY,
                    role_name VARCHAR(32) NOT NULL UNIQUE
                )
                """);

        jdbcTemplate.execute("""
                CREATE TABLE users (
                    id BIGSERIAL PRIMARY KEY,
                    first_name VARCHAR(50) NOT NULL,
                    last_name VARCHAR(60),
                    email VARCHAR(255) NOT NULL UNIQUE,
                    password_hash CHAR(60) NOT NULL,
                    role_id BIGINT NOT NULL REFERENCES roles(id),
                    phone VARCHAR(20),
                    active BOOLEAN NOT NULL DEFAULT true,
                    birth_date DATE NOT NULL
                )
                """);

        jdbcTemplate.update("INSERT INTO roles (role_name) VALUES (?)", "USER");
        jdbcTemplate.update("INSERT INTO roles (role_name) VALUES (?)", "ADMIN");
    }

    private User createTestUser(String email) {
        return new User(
                null,
                "Max",
                "Demydov",
                email,
                PASSWORD_HASH,
                User.Role.USER,
                "+421900123456",
                true,
                LocalDate.of(2005, 10, 15)
        );
    }

    @Test
    void create_shouldSaveUserAndReturnIt() {
        User user = createTestUser("max@example.com");
        User created = userDao.create(user);

        assertNotNull(created.id());
        assertEquals("Max", created.firstName());
        assertEquals("Demydov", created.lastName());
        assertEquals("max@example.com", created.email());
        assertEquals(User.Role.USER, created.role());
        assertEquals("+421900123456", created.phoneNumber());
        assertTrue(created.active());
        assertEquals(LocalDate.of(2005, 10, 15), created.birthDate());
    }

    @Test
    void create_shouldNormalizeEmail() {
        User user = createTestUser("  MAX@Example.COM  ");

        User created = userDao.create(user);
        assertEquals("max@example.com", created.email());
    }

    @Test
    void create_shouldRejectNullUser() {
        assertThrows(IllegalArgumentException.class, () -> userDao.create(null));
    }

    @Test
    void create_shouldRejectExistingUser() {
        User user = createTestUser("max@example.com").withId(10L);
        assertThrows(IllegalArgumentException.class, () -> userDao.create(user));
    }

    @Test
    void create_shouldRejectEmptyEmail() {
        User user = createTestUser(" ");
        assertThrows(IllegalArgumentException.class, () -> userDao.create(user));
    }

    @Test
    void create_shouldRejectNullRole() {
        User user = createTestUser("max@example.com").withRole(null);
        assertThrows(IllegalArgumentException.class, () -> userDao.create(user));
    }

    @Test
    void findById_shouldReturnUser() {
        User created = userDao.create(createTestUser("max@example.com"));

        User found = userDao.findById(created.id());
        assertEquals(created, found);
    }

    @Test
    void findById_shouldThrowWhenUserDoesNotExist() {
        assertThrows(NoSuchElementException.class, () -> userDao.findById(999L));
    }

    @Test
    void findById_shouldRejectNullId() {
        assertThrows(IllegalArgumentException.class, () -> userDao.findById(null));
    }

    @Test
    void findByEmail_shouldReturnUser() {
        userDao.create(createTestUser("max@example.com"));
        User found = userDao.findByEmail("max@example.com");

        assertEquals("max@example.com", found.email());
        assertEquals(User.Role.USER, found.role());
    }

    @Test
    void findByEmail_shouldNormalizeEmail() {
        userDao.create(createTestUser("max@example.com"));

        User found = userDao.findByEmail("  MAX@EXAMPLE.COM  ");
        assertEquals("max@example.com", found.email());
    }

    @Test
    void findByEmail_shouldThrowWhenUserDoesNotExist() {
        assertThrows(NoSuchElementException.class, () -> userDao.findByEmail("unknown@example.com"));
    }

    @Test
    void findByEmail_shouldRejectEmptyEmail() {
        assertThrows(IllegalArgumentException.class, () -> userDao.findByEmail(" "));
    }

    @Test
    void findAll_shouldReturnAllUsersInIdOrder() {
        userDao.create(createTestUser("first@example.com"));
        userDao.create(createTestUser("second@example.com"));
        userDao.create(createTestUser("third@example.com"));

        List<User> users = userDao.findAll();

        assertEquals(3, users.size());
        assertEquals("first@example.com", users.get(0).email());
        assertEquals("second@example.com", users.get(1).email());
        assertEquals("third@example.com", users.get(2).email());
    }

    @Test
    void findAll_shouldReturnEmptyListWhenNoUsersExist() {
        List<User> users = userDao.findAll();

        assertNotNull(users);
        assertTrue(users.isEmpty());
    }

    @Test
    void update_shouldModifyUserData() {
        User created = userDao.create(createTestUser("max@example.com"));

        User updated = created
                .withFirstName("Updated")
                .withLastName("Surname")
                .withEmail("updated@example.com")
                .withPhoneNumber("+421911111111")
                .withBirthDate(LocalDate.of(2004, 5, 20));

        userDao.update(updated);

        User found = userDao.findById(created.id());

        assertEquals("Updated", found.firstName());
        assertEquals("Surname", found.lastName());
        assertEquals("updated@example.com", found.email());
        assertEquals("+421911111111", found.phoneNumber());
        assertEquals(LocalDate.of(2004, 5, 20), found.birthDate());

        // update() must not change the password or role.
        assertEquals(created.passwordHash(), found.passwordHash());
        assertEquals(created.role(), found.role());
    }

    @Test
    void update_shouldThrowWhenUserDoesNotExist() {
        User user = createTestUser("max@example.com").withId(999L);

        assertThrows(NoSuchElementException.class, () -> userDao.update(user));
    }

    @Test
    void update_shouldRejectNullUser() {
        assertThrows(IllegalArgumentException.class, () -> userDao.update(null));
    }

    @Test
    void update_shouldRejectNullId() {
        User user = createTestUser("max@example.com");

        assertThrows(IllegalArgumentException.class, () -> userDao.update(user));
    }

    @Test
    void deactivate_shouldSetUserInactive() {
        User created = userDao.create(createTestUser("max@example.com"));
        userDao.deactivate(created.id());

        User found = userDao.findById(created.id());
        assertFalse(found.active());
    }

    @Test
    void reactivate_shouldSetUserActive() {
        User created = userDao.create(createTestUser("max@example.com").withActive(false));
        userDao.reactivate(created.id());

        User found = userDao.findById(created.id());
        assertTrue(found.active());
    }

    @Test
    void deactivate_shouldThrowWhenUserDoesNotExist() {
        assertThrows(NoSuchElementException.class, () -> userDao.deactivate(999L));
    }

    @Test
    void reactivate_shouldThrowWhenUserDoesNotExist() {
        assertThrows(NoSuchElementException.class, () -> userDao.reactivate(999L));
    }

    @Test
    void deactivate_shouldRejectNullId() {
        assertThrows(IllegalArgumentException.class, () -> userDao.deactivate(null));
    }

    @Test
    void reactivate_shouldRejectNullId() {
        assertThrows(IllegalArgumentException.class, () -> userDao.reactivate(null));
    }
}
