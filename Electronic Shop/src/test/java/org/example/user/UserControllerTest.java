package org.example.user;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserDao userDao;

    @InjectMocks
    private UserController userController;

    private MockMvc mockMvc;

    private User user;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(userController)
                .build();

        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.findAndRegisterModules();

        user = new User(
                1L,
                "Max",
                "Demydov",
                "max@example.com",
                PasswordUtil.hash("password123"),
                User.Role.USER,
                "+421900123456",
                true,
                LocalDate.of(2005, 10, 15)
        );
    }

    @Test
    void loginShouldReturnUserWhenCredentialsAreCorrect() throws Exception {
        when(userDao.findByEmail("max@example.com")).thenReturn(user);

        mockMvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "max@example.com",
                                    "password": "password123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("max@example.com"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void loginShouldReturnUnauthorizedForWrongPassword() throws Exception {
        when(userDao.findByEmail("max@example.com")).thenReturn(user);

        mockMvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "max@example.com",
                                    "password": "wrongPassword"
                                }
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void loginShouldReturnUnauthorizedForUnknownEmail() throws Exception {
        when(userDao.findByEmail("unknown@example.com")).thenThrow(new NoSuchElementException());

        mockMvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "unknown@example.com",
                                    "password": "password123"
                                }
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void loginShouldRejectInactiveUser() throws Exception {
        User inactiveUser = user.withActive(false);

        when(userDao.findByEmail("max@example.com")).thenReturn(inactiveUser);

        mockMvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "max@example.com",
                                    "password": "password123"
                                }
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void registerShouldRejectShortPassword() throws Exception {
        mockMvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "firstName": "Max",
                                    "lastName": "Demydov",
                                    "email": "max@example.com",
                                    "password": "123"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verify(userDao, never()).create(any());
    }

    @Test
    void registerShouldRejectMissingRequiredFields() throws Exception {
        mockMvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "firstName": "",
                                    "lastName": "Demydov",
                                    "email": "",
                                    "password": "password123"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verify(userDao, never()).create(any());
    }

    @Test
    void registerShouldRejectExistingEmail() throws Exception {
        when(userDao.findByEmail("max@example.com")).thenReturn(user);

        mockMvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "firstName": "Max",
                                    "lastName": "Demydov",
                                    "email": "max@example.com",
                                    "password": "password123"
                                }
                                """))
                .andExpect(status().isConflict());

        verify(userDao, never()).create(any());
    }

    @Test
    void findByIdShouldReturnUser() throws Exception {
        when(userDao.findById(1L)).thenReturn(user);

        mockMvc.perform(get("/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstName").value("Max"))
                .andExpect(jsonPath("$.email").value("max@example.com"));
    }

    @Test
    void findByIdShouldReturnNotFoundWhenUserDoesNotExist() throws Exception {
        when(userDao.findById(99L)).thenThrow(new NoSuchElementException());

        mockMvc.perform(get("/users/99")).andExpect(status().isNotFound());
    }

    @Test
    void findByEmailShouldReturnUser() throws Exception {
        when(userDao.findByEmail("max@example.com")).thenReturn(user);

        mockMvc.perform(get("/users/by-email")
                        .param("email", "max@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("max@example.com"));
    }

    @Test
    void findAllShouldReturnUsers() throws Exception {
        User secondUser = user.withId(2L).withEmail("second@example.com");

        when(userDao.findAll()).thenReturn(List.of(user, secondUser));

        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].email").value("max@example.com"))
                .andExpect(jsonPath("$[1].email").value("second@example.com"));
    }

    @Test
    void updateShouldRejectDifferentIds() throws Exception {
        mockMvc.perform(put("/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "id": 2,
                                    "firstName": "Max",
                                    "lastName": "Demydov",
                                    "email": "max@example.com",
                                    "role": "USER",
                                    "phoneNumber": "+421900123456",
                                    "active": true,
                                    "birthDate": "2005-10-15"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verify(userDao, never()).update(any());
    }

    @Test
    void deactivateShouldReturnSuccess() throws Exception {
        doNothing().when(userDao).deactivate(1L);

        mockMvc.perform(patch("/users/1/deactivate")).andExpect(status().isNoContent());;
        verify(userDao).deactivate(1L);
    }

    @Test
    void reactivateShouldReturnSuccess() throws Exception {
        doNothing().when(userDao).reactivate(1L);

        mockMvc.perform(patch("/users/1/reactivate")).andExpect(status().isNoContent());;
        verify(userDao).reactivate(1L);
    }

    @Test
    void deactivateShouldReturnNotFoundForUnknownUser() throws Exception {
        doThrow(new NoSuchElementException()).when(userDao).deactivate(99L);
        mockMvc.perform(patch("/users/99/deactivate")).andExpect(status().isNotFound());
    }
}