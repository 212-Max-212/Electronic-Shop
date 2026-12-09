package org.example.orders;

import org.example.outdated.MemoryUserDao;
import org.example.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class MemoryUserDaoTest {

    private MemoryUserDao dao;

    private final LocalDate birthDate = LocalDate.of(2000, 5, 15);

    @BeforeEach
    void setUp() {
        dao = new MemoryUserDao();
    }

    private User createUser(String firstName, String lastName, String email, User.Role role, boolean active) {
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

    private User addUser(String firstName, String lastName, String email, User.Role role, boolean active) {
        return dao.create(createUser(firstName, lastName, email, role, active));
    }

    // create

    @Test
    void createAssignsId() {
        User created = addUser("John", "Smith", "john@example.com", User.Role.CUSTOMER, true);
        assertEquals(1L, created.id());
    }

    @Test
    void createIncrementsId() {
        User first = addUser("John", "Smith", "john@example.com", User.Role.CUSTOMER, true);
        User second = addUser("Jane", "Smith", "jane@example.com", User.Role.ADMIN, true);

        assertEquals(1L, first.id());
        assertEquals(2L, second.id());
    }

    @Test
    void createRejectsUserWithExistingId() {
        User user = createUser("John", "Smith", "john@example.com", User.Role.CUSTOMER, true).withId(10L);
        assertThrows(IllegalArgumentException.class, () -> dao.create(user));
    }

    // findById

    @Test
    void findByIdReturnsUser() {
        User created = addUser("John", "Smith", "john@example.com", User.Role.CUSTOMER, true);
        assertEquals(created, dao.findById(created.id()));
    }

    @Test
    void findByIdThrowsWhenUserDoesNotExist() {
        assertThrows(NoSuchElementException.class, () -> dao.findById(100L));
    }

    @Test
    void findByIdThrowsWhenIdIsNull() {
        assertThrows(NoSuchElementException.class, () -> dao.findById(null));
    }

    // findByFirstName

    @Test
    void findByFirstNameReturnsUser() {
        User created = addUser("John", "Smith", "john@example.com", User.Role.CUSTOMER, true);
        assertEquals(created, dao.findByFirstName("John"));
    }

    @Test
    void findByFirstNameThrowsWhenUserDoesNotExist() {
        assertThrows(NoSuchElementException.class, () -> dao.findByFirstName("Unknown"));
    }

    // findByLastName

    @Test
    void findByLastNameReturnsUser() {
        User created = addUser("John", "Smith", "john@example.com", User.Role.CUSTOMER, true);
        assertEquals(created, dao.findByLastName("Smith"));
    }

    @Test
    void findByLastNameThrowsWhenUserDoesNotExist() {
        assertThrows(NoSuchElementException.class, () -> dao.findByLastName("Unknown"));
    }

    // findByEmail

    @Test
    void findByEmailReturnsUser() {
        User created = addUser("John", "Smith", "john@example.com", User.Role.CUSTOMER, true);
        assertEquals(created, dao.findByEmail("john@example.com"));
    }

    @Test
    void findByEmailThrowsWhenUserDoesNotExist() {
        assertThrows(NoSuchElementException.class, () -> dao.findByEmail("unknown@example.com"));
    }

    // findAll

    @Test
    void findAllReturnsAllUsers() {
        addUser("John", "Smith", "john@example.com", User.Role.CUSTOMER, true);
        addUser("Jane", "Smith", "jane@example.com", User.Role.ADMIN, true);

        assertEquals(2, dao.findAll().size());
    }

    @Test
    void findAllReturnsEmptyListWhenThereAreNoUsers() {
        assertTrue(dao.findAll().isEmpty());
    }

    @Test
    void findAllReturnsUnmodifiableList() {
        addUser("John", "Smith", "john@example.com", User.Role.CUSTOMER, true);
        assertThrows(UnsupportedOperationException.class, () -> dao.findAll().clear());
    }

    // update

    @Test
    void updateReplacesUser() {
        User created = addUser("John", "Smith", "john@example.com", User.Role.CUSTOMER, true);
        User updated = created.withFirstName("James");

        dao.update(updated);
        assertEquals(updated, dao.findById(created.id()));
    }

    @Test
    void updateThrowsWhenUserDoesNotExist() {
        User user = createUser("John", "Smith", "john@example.com", User.Role.CUSTOMER, true).withId(100L);
        assertThrows(NoSuchElementException.class, () -> dao.update(user));
    }

    @Test
    void updateThrowsWhenIdIsNull() {
        User user = createUser("John", "Smith", "john@example.com", User.Role.CUSTOMER, true);
        assertThrows(NoSuchElementException.class, () -> dao.update(user));
    }

    // deactivate

    @Test
    void deactivateSetsActiveToFalse() {
        User created = addUser("John", "Smith", "john@example.com", User.Role.CUSTOMER, true);
        dao.deactivate(created.id());
        assertFalse(dao.findById(created.id()).active());
    }

    @Test
    void deactivateThrowsWhenUserDoesNotExist() {
        assertThrows(NoSuchElementException.class, () -> dao.deactivate(100L));
    }

    @Test
    void deactivateThrowsWhenIdIsNull() {
        assertThrows(NoSuchElementException.class, () -> dao.deactivate(null));
    }

    // reactivate

    @Test
    void reactivateSetsActiveToTrue() {
        User created = addUser("John", "Smith", "john@example.com", User.Role.CUSTOMER, false);
        dao.reactivate(created.id());
        assertTrue(dao.findById(created.id()).active());
    }

    @Test
    void reactivateThrowsWhenUserDoesNotExist() {
        assertThrows(NoSuchElementException.class, () -> dao.reactivate(100L));
    }

    @Test
    void reactivateThrowsWhenIdIsNull() {
        assertThrows(NoSuchElementException.class, () -> dao.reactivate(null));
    }
}
