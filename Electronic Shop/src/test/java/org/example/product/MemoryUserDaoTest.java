package org.example.product;

import org.example.user.MemoryUserDao;
import org.example.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryUserDaoTest {

    private MemoryUserDao dao;

    private final LocalDate birthDate = LocalDate.of(2000, 5, 15);

    @BeforeEach
    void setUp() {
        dao = new MemoryUserDao();
    }

    private User createUser(
            String firstName,
            String lastName,
            String email,
            User.Role role,
            boolean active
    ) {
        return new User(
                null,
                firstName,
                lastName,
                email,
                "hashed_password",
                role,
                "+421900123456",
                active,
                birthDate
        );
    }

    private User addUser(
            String firstName,
            String lastName,
            String email,
            User.Role role,
            boolean active
    ) {
        return dao.create(createUser(firstName, lastName, email, role, active));
    }

    // CREATE

    @Test
    void createShouldAssignId() {
        User user = createUser("John", "Smith", "john@example.com", User.Role.USER, true);
        User created = dao.create(user);

        assertEquals(1L, created.id());
        assertEquals(user.firstName(), created.firstName());
        assertEquals(user.email(), created.email());
    }

    @Test
    void createShouldIncrementIds() {
        User first = addUser("John", "Smith", "john@example.com", User.Role.USER, true);
        User second = addUser("Jane", "Doe", "jane@example.com", User.Role.ADMIN, true);

        assertEquals(1L, first.id());
        assertEquals(2L, second.id());
    }

    @Test
    void createShouldRejectUserWithExistingId() {
        User user = createUser("John", "Smith", "john@example.com", User.Role.USER, true).withId(100L);
        assertThrows(IllegalArgumentException.class, () -> dao.create(user));
    }

    // FIND BY ID

    @Test
    void findByIdShouldReturnUser() {
        User created = addUser("John", "Smith", "john@example.com", User.Role.USER, true);
        assertEquals(created, dao.findById(created.id()));
    }

    @Test
    void findByIdShouldThrowWhenUserDoesNotExist() {
        assertThrows(NoSuchElementException.class, () -> dao.findById(100L));
    }

    @Test
    void findByIdShouldThrowWhenIdIsNull() {
        assertThrows(NoSuchElementException.class, () -> dao.findById(null));
    }

    // FIND BY FIRST NAME

    @Test
    void findByFirstNameShouldReturnUser() {
        User created = addUser("John", "Smith", "john@example.com", User.Role.USER, true);
        assertEquals(created, dao.findByFirstName("John"));
    }

    @Test
    void findByFirstNameShouldThrowWhenUserDoesNotExist() {
        assertThrows(NoSuchElementException.class, () -> dao.findByFirstName("Unknown"));
    }

    // FIND BY LAST NAME

    @Test
    void findByLastNameShouldReturnUser() {
        User created = addUser("John", "Smith", "john@example.com", User.Role.USER, true);
        assertEquals(created, dao.findByLastName("Smith"));
    }

    @Test
    void findByLastNameShouldThrowWhenUserDoesNotExist() {
        assertThrows(NoSuchElementException.class, () -> dao.findByLastName("Unknown"));
    }

    // FIND BY EMAIL

    @Test
    void findByEmailShouldReturnUser() {
        User created = addUser("John", "Smith", "john@example.com", User.Role.USER, true);
        assertEquals(created, dao.findByEmail("john@example.com"));
    }

    @Test
    void findByEmailShouldThrowWhenUserDoesNotExist() {
        assertThrows(NoSuchElementException.class, () -> dao.findByEmail("unknown@example.com"));
    }

    // FIND ALL

    @Test
    void findAllShouldReturnAllUsers() {
        addUser("John", "Smith", "john@example.com", User.Role.USER, true);
        addUser("Jane", "Doe", "jane@example.com", User.Role.ADMIN, true);

        assertEquals(2, dao.findAll().size());
    }

    @Test
    void findAllShouldReturnEmptyListWhenNoUsersExist() {
        assertTrue(dao.findAll().isEmpty());
    }

    @Test
    void findAllShouldReturnImmutableList() {
        addUser("John", "Smith", "john@example.com", User.Role.USER, true);
        assertThrows(UnsupportedOperationException.class, () -> dao.findAll().clear());
    }

    // UPDATE

    @Test
    void updateShouldReplaceExistingUser() {
        User created = addUser("John", "Smith", "john@example.com", User.Role.USER, true);
        User updated = created
                .withFirstName("Johnny")
                .withEmail("johnny@example.com");

        dao.update(updated);
        assertEquals(updated, dao.findById(created.id()));
    }

    @Test
    void updateShouldThrowWhenUserDoesNotExist() {
        User user = createUser("John", "Smith", "john@example.com", User.Role.USER, true).withId(100L);
        assertThrows(NoSuchElementException.class, () -> dao.update(user));
    }

    @Test
    void updateShouldThrowWhenIdIsNull() {
        User user = createUser("John", "Smith", "john@example.com", User.Role.USER, true);
        assertThrows(NoSuchElementException.class, () -> dao.update(user));
    }

    // DEACTIVATE

    @Test
    void deactivateShouldSetActiveToFalse() {
        User created = addUser("John", "Smith", "john@example.com", User.Role.USER, true);

        dao.deactivate(created.id());
        assertFalse(dao.findById(created.id()).active());
    }

    @Test
    void deactivateShouldDoNothingWhenUserDoesNotExist() {
        assertDoesNotThrow(() -> dao.deactivate(100L));
    }

    @Test
    void deactivateShouldDoNothingWhenIdIsNull() {
        assertDoesNotThrow(() -> dao.deactivate(null));
    }

    // REACTIVATE

    @Test
    void reactivateShouldSetActiveToTrue() {
        User created = addUser("John", "Smith", "john@example.com", User.Role.USER, false);

        dao.reactivate(created.id());
        assertTrue(dao.findById(created.id()).active());
    }

    @Test
    void reactivateShouldThrowWhenUserDoesNotExist() {
        assertThrows(IllegalArgumentException.class, () -> dao.reactivate(100L));
    }

    @Test
    void reactivateShouldThrowWhenIdIsNull() {
        assertThrows(IllegalArgumentException.class,() -> dao.reactivate(null));
    }
}
