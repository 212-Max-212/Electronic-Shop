package org.example.orders.address;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.NoSuchElementException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AddressControllerTest {

    private AddressDao addressDao;
    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    private final Address address = new Address(
            1L,
            10L,
            "Hlavna",
            "15",
            "Kosice",
            "04001",
            "SK",
            true
    );

    @BeforeEach
    void setUp() {
        addressDao = mock(AddressDao.class);
        objectMapper = new ObjectMapper();

        mockMvc = MockMvcBuilders
                .standaloneSetup(new AddressController(addressDao))
                .build();
    }

    @Test
    void createShouldReturnCreatedAddress() throws Exception {
        when(addressDao.create(any(Address.class))).thenReturn(address);

        mockMvc.perform(post("/addresses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(address)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.userId").value(10))
                .andExpect(jsonPath("$.street").value("Hlavna"))
                .andExpect(jsonPath("$.active").value(true));

        verify(addressDao).create(any(Address.class));
    }

    @Test
    void createShouldReturnBadRequestWhenAddressIsInvalid() throws Exception {
        when(addressDao.create(any(Address.class))).thenThrow(new IllegalArgumentException("Invalid address"));

        mockMvc.perform(post("/addresses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(address)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void findByIdShouldReturnAddress() throws Exception {
        when(addressDao.findById(1L)).thenReturn(address);

        mockMvc.perform(get("/addresses/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.street").value("Hlavna"))
                .andExpect(jsonPath("$.city").value("Kosice"));

        verify(addressDao).findById(1L);
    }

    @Test
    void findByIdShouldReturnNotFoundWhenAddressDoesNotExist() throws Exception {
        when(addressDao.findById(999L)).thenThrow(new NoSuchElementException("Address not found"));
        mockMvc.perform(get("/addresses/999")).andExpect(status().isNotFound());
    }

    @Test
    void findByIdShouldReturnBadRequestWhenIdIsInvalid() throws Exception {
        when(addressDao.findById(0L)).thenThrow(new IllegalArgumentException("Id must be positive"));
        mockMvc.perform(get("/addresses/0")).andExpect(status().isBadRequest());
    }

    @Test
    void findAllShouldReturnAllAddresses() throws Exception {
        when(addressDao.findAll()).thenReturn(List.of(address));

        mockMvc.perform(get("/addresses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].street").value("Hlavna"));

        verify(addressDao).findAll();
    }

    @Test
    void findByUserIdShouldReturnUsersAddresses() throws Exception {
        when(addressDao.findByUserId(10L)).thenReturn(List.of(address));

        mockMvc.perform(get("/addresses/user/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].userId").value(10))
                .andExpect(jsonPath("$[0].street").value("Hlavna"));

        verify(addressDao).findByUserId(10L);
    }

    @Test
    void findByUserIdShouldReturnBadRequestWhenIdIsInvalid() throws Exception {
        when(addressDao.findByUserId(0L)).thenThrow(new IllegalArgumentException("User id must be positive"));
        mockMvc.perform(get("/addresses/user/0")).andExpect(status().isBadRequest());
    }

    @Test
    void findActiveByUserIdShouldReturnActiveAddresses() throws Exception {
        when(addressDao.findActiveByUserId(10L)).thenReturn(List.of(address));

        mockMvc.perform(get("/addresses/user/10/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].active").value(true));

        verify(addressDao).findActiveByUserId(10L);
    }

    @Test
    void findActiveByUserIdShouldReturnBadRequestWhenIdIsInvalid() throws Exception {
        when(addressDao.findActiveByUserId(0L)).thenThrow(new IllegalArgumentException("User id must be positive"));
        mockMvc.perform(get("/addresses/user/0/active")).andExpect(status().isBadRequest());
    }

    @Test
    void updateShouldReturnNoContent() throws Exception {
        mockMvc.perform(put("/addresses/5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(address)))
                .andExpect(status().isNoContent());

        verify(addressDao).update(argThat(updated ->
                updated.id().equals(5L)
                        && updated.userId().equals(address.userId())
                        && updated.street().equals(address.street())
        ));
    }

    @Test
    void updateShouldReturnBadRequestWhenAddressIsInvalid() throws Exception {
        doThrow(new IllegalArgumentException("Invalid address")).when(addressDao).update(any(Address.class));

        mockMvc.perform(put("/addresses/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(address)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateShouldReturnNotFoundWhenAddressDoesNotExist() throws Exception {
        doThrow(new NoSuchElementException("Address not found")).when(addressDao).update(any(Address.class));

        mockMvc.perform(put("/addresses/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(address)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deactivateShouldReturnNoContent() throws Exception {
        mockMvc.perform(patch("/addresses/1/deactivate")).andExpect(status().isNoContent());
        verify(addressDao).deactivate(1L);
    }

    @Test
    void deactivateShouldReturnNotFoundWhenAddressDoesNotExist() throws Exception {
        doThrow(new NoSuchElementException("Address not found")).when(addressDao).deactivate(999L);
        mockMvc.perform(patch("/addresses/999/deactivate")).andExpect(status().isNotFound());
    }

    @Test
    void deactivateShouldReturnBadRequestWhenIdIsInvalid() throws Exception {
        doThrow(new IllegalArgumentException("Id must be positive")).when(addressDao).deactivate(0L);
        mockMvc.perform(patch("/addresses/0/deactivate")).andExpect(status().isBadRequest());
    }

    @Test
    void reactivateShouldReturnNoContent() throws Exception {
        mockMvc.perform(patch("/addresses/1/reactivate")).andExpect(status().isNoContent());
        verify(addressDao).reactivate(1L);
    }

    @Test
    void reactivateShouldReturnNotFoundWhenAddressDoesNotExist() throws Exception {
        doThrow(new NoSuchElementException("Address not found")).when(addressDao).reactivate(999L);
        mockMvc.perform(patch("/addresses/999/reactivate")).andExpect(status().isNotFound());
    }

    @Test
    void reactivateShouldReturnBadRequestWhenIdIsInvalid() throws Exception {
        doThrow(new IllegalArgumentException("Id must be positive")).when(addressDao).reactivate(0L);
        mockMvc.perform(patch("/addresses/0/reactivate")).andExpect(status().isBadRequest());
    }
}
