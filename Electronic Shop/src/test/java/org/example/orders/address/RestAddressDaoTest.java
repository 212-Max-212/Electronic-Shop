package org.example.orders.address;

import org.example.rest.RestClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RestAddressDaoTest {

    private RestClient restClient;
    private RestAddressDao addressDao;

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
        restClient = mock(RestClient.class);
        addressDao = new RestAddressDao(restClient);
    }

    @Test
    void createShouldSendPostRequest() {
        when(restClient.post("/addresses", address, Address.class)).thenReturn(address);
        Address result = addressDao.create(address);

        assertEquals(address, result);
        verify(restClient).post("/addresses", address, Address.class);
    }

    @Test
    void createShouldRejectNullAddress() {
        assertThrows(IllegalArgumentException.class, () -> addressDao.create(null));

        verifyNoInteractions(restClient);
    }

    @Test
    void findByIdShouldSendGetRequest() {
        when(restClient.get("/addresses/1", Address.class)).thenReturn(address);

        Address result = addressDao.findById(1L);

        assertEquals(address, result);
        verify(restClient).get("/addresses/1", Address.class);
    }

    @Test
    void findByIdShouldRejectInvalidId() {
        assertThrows(IllegalArgumentException.class, () -> addressDao.findById(null));
        assertThrows(IllegalArgumentException.class, () -> addressDao.findById(0L));

        verifyNoInteractions(restClient);
    }

    @Test
    void findByUserIdShouldSendGetListRequest() {
        List<Address> addresses = List.of(address);

        when(restClient.getList("/addresses/user/10", Address.class)).thenReturn(addresses);
        List<Address> result = addressDao.findByUserId(10L);

        assertEquals(addresses, result);
        verify(restClient).getList("/addresses/user/10", Address.class);
    }

    @Test
    void findActiveByUserIdShouldSendGetListRequest() {
        List<Address> addresses = List.of(address);

        when(restClient.getList("/addresses/user/10/active", Address.class)).thenReturn(addresses);
        List<Address> result = addressDao.findActiveByUserId(10L);

        assertEquals(addresses, result);
        verify(restClient).getList("/addresses/user/10/active", Address.class);
    }

    @Test
    void findByUserIdAndFindActiveByUserIdShouldRejectInvalidId() {
        assertThrows(IllegalArgumentException.class, () -> addressDao.findByUserId(null));
        assertThrows(IllegalArgumentException.class, () -> addressDao.findActiveByUserId(0L));

        verifyNoInteractions(restClient);
    }

    @Test
    void findAllShouldSendGetListRequest() {
        List<Address> addresses = List.of(address);

        when(restClient.getList("/addresses", Address.class)).thenReturn(addresses);
        List<Address> result = addressDao.findAll();

        assertEquals(addresses, result);
        verify(restClient).getList("/addresses", Address.class);
    }

    @Test
    void updateShouldSendPutRequest() {
        addressDao.update(address);
        verify(restClient).put("/addresses/1", address);
    }

    @Test
    void updateShouldRejectNullAddress() {
        assertThrows(IllegalArgumentException.class, () -> addressDao.update(null));
        verifyNoInteractions(restClient);
    }

    @Test
    void updateShouldRejectInvalidId() {
        assertThrows(IllegalArgumentException.class, () -> addressDao.update(address.withId(0L)));
        verifyNoInteractions(restClient);
    }

    @Test
    void deactivateShouldSendPatchRequest() {
        addressDao.deactivate(1L);
        verify(restClient).patch("/addresses/1/deactivate", null);
    }

    @Test
    void reactivateShouldSendPatchRequest() {
        addressDao.reactivate(1L);
        verify(restClient).patch("/addresses/1/reactivate", null);
    }

    @Test
    void deactivateAndReactivateShouldRejectInvalidId() {
        assertThrows(IllegalArgumentException.class, () -> addressDao.deactivate(null));
        assertThrows(IllegalArgumentException.class, () -> addressDao.reactivate(0L));

        verifyNoInteractions(restClient);
    }
}
