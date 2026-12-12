package org.example.user;

import org.example.rest.RestClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RestUserDaoTest {

    @Mock
    private RestClient restClient;

    private RestUserDao userDao;
    private User user;
    private UserResponse userResponse;

    @BeforeEach
    void setUp() {
        userDao = new RestUserDao(restClient);

        user = new User(
                1L,
                "Max",
                "Demydov",
                "max@example.com",
                "passwordHash",
                User.Role.USER,
                "+421900123456",
                true,
                LocalDate.of(2005, 10, 15)
        );

        userResponse = UserResponse.from(user);
    }

    @Test
    void createShouldThrowUnsupportedOperationException() {
        assertThrows(UnsupportedOperationException.class, () -> userDao.create(user));
        verifyNoInteractions(restClient);
    }

    @Test
    void findByIdShouldReturnUser() {
        when(restClient.get("/users/1", UserResponse.class)).thenReturn(userResponse);
        User result = userDao.findById(1L);

        assertEquals(user.withPasswordHash(null), result);
        verify(restClient).get("/users/1", UserResponse.class);
    }

    @Test
    void findByEmailShouldReturnUser() {
        when(restClient.get("/users/by-email?email=max%40example.com", UserResponse.class)).thenReturn(userResponse);
        User result = userDao.findByEmail("max@example.com");

        assertEquals(user.withPasswordHash(null), result);
        verify(restClient).get("/users/by-email?email=max%40example.com", UserResponse.class);
    }

    @Test
    void findByEmailShouldTrimEmail() {
        when(restClient.get("/users/by-email?email=max%40example.com", UserResponse.class)).thenReturn(userResponse);

        User result = userDao.findByEmail("  max@example.com  ");
        assertEquals(user.withPasswordHash(null), result);
    }

    @Test
    void findByEmailShouldEncodeSpecialCharacters() {
        when(restClient.get("/users/by-email?email=max%2Btest%40example.com", UserResponse.class)).thenReturn(userResponse);

        User result = userDao.findByEmail("max+test@example.com");

        assertEquals(user.withPasswordHash(null), result);
        verify(restClient).get("/users/by-email?email=max%2Btest%40example.com", UserResponse.class);
    }

    @Test
    void findByEmailShouldRejectNullEmail() {
        assertThrows(IllegalArgumentException.class, () -> userDao.findByEmail(null));
        verifyNoInteractions(restClient);
    }

    @Test
    void findByEmailShouldRejectBlankEmail() {
        assertThrows(IllegalArgumentException.class, () -> userDao.findByEmail("   "));
        verifyNoInteractions(restClient);
    }

    @Test
    void findAllShouldReturnUsers() {
        User secondUser = user.withId(2L).withEmail("second@example.com");

        when(restClient.getList("/users", UserResponse.class))
                .thenReturn(List.of(UserResponse.from(user), UserResponse.from(secondUser)));

        List<User> result = userDao.findAll();

        assertEquals(2, result.size());
        assertEquals(user.withPasswordHash(null), result.get(0));
        assertEquals(secondUser.withPasswordHash(null), result.get(1));

        verify(restClient).getList("/users", UserResponse.class);
    }

    @Test
    void findAllShouldReturnEmptyList() {
        when(restClient.getList("/users", UserResponse.class))
                .thenReturn(List.of());

        List<User> result = userDao.findAll();
        assertTrue(result.isEmpty());
    }

    @Test
    void updateShouldCallRestClient() {
        userDao.update(user);
        verify(restClient).put("/users/1", user);
    }

    @Test
    void updateShouldRejectNullUser() {
        assertThrows(IllegalArgumentException.class, () -> userDao.update(null));
        verifyNoInteractions(restClient);
    }

    @Test
    void updateShouldRejectUserWithoutId() {
        User userWithoutId = user.withId(null);

        assertThrows(IllegalArgumentException.class, () -> userDao.update(userWithoutId));
        verifyNoInteractions(restClient);
    }

    @Test
    void deactivateShouldCallRestClient() {
        userDao.deactivate(1L);
        verify(restClient).patch("/users/1/deactivate", null);
    }

    @Test
    void reactivateShouldCallRestClient() {
        userDao.reactivate(1L);
        verify(restClient).patch("/users/1/reactivate", null);
    }
}
