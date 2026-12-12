package org.example.brand;

import org.example.rest.RestClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RestBrandDaoTest {

    @Mock
    private RestClient restClient;

    private RestBrandDao brandDao;

    @BeforeEach
    void setUp() {
        brandDao = new RestBrandDao(restClient);
    }

    @Test
    void createShouldSendPostRequest() {
        Brand brand = new Brand(null, "Samsung");
        Brand created = new Brand(1L, "Samsung");

        when(restClient.post("/brands", brand, Brand.class)).thenReturn(created);
        Brand result = brandDao.create(brand);

        assertEquals(created, result);
        verify(restClient).post("/brands", brand, Brand.class);
    }

    @Test
    void findByIdShouldSendGetRequest() {
        Brand expected = new Brand(1L, "Samsung");

        when(restClient.get("/brands/1", Brand.class)).thenReturn(expected);
        Brand result = brandDao.findById(1L);

        assertEquals(expected, result);
        verify(restClient).get("/brands/1", Brand.class);
    }

    @Test
    void findByNameShouldReturnMatchingBrand() {
        List<Brand> brands = List.of(
                new Brand(1L, "Samsung"),
                new Brand(2L, "Apple"),
                new Brand(3L, "Lenovo")
        );

        when(restClient.getList("/brands", Brand.class)).thenReturn(brands);
        Brand result = brandDao.findByName("Apple");

        assertEquals(new Brand(2L, "Apple"), result);
        verify(restClient).getList("/brands", Brand.class);
    }

    @Test
    void findByNameShouldIgnoreCase() {
        List<Brand> brands = List.of(new Brand(1L, "Samsung"), new Brand(2L, "Apple"));
        when(restClient.getList("/brands", Brand.class)).thenReturn(brands);

        Brand result = brandDao.findByName("aPpLe");
        assertEquals(new Brand(2L, "Apple"), result);
    }

    @Test
    void findByNameShouldThrowWhenBrandDoesNotExist() {
        when(restClient.getList("/brands", Brand.class)).thenReturn(List.of(new Brand(1L, "Samsung")));
        assertThrows(NoSuchElementException.class, () -> brandDao.findByName("Unknown"));
    }

    @Test
    void findByNameShouldThrowWhenListIsEmpty() {
        when(restClient.getList("/brands", Brand.class)).thenReturn(List.of());
        assertThrows(NoSuchElementException.class, () -> brandDao.findByName("Samsung"));
    }

    @Test
    void findAllShouldReturnAllBrands() {
        List<Brand> expected = List.of(new Brand(1L, "Samsung"), new Brand(2L, "Apple"));

        when(restClient.getList("/brands", Brand.class)).thenReturn(expected);
        List<Brand> result = brandDao.findAll();

        assertEquals(expected, result);
        verify(restClient).getList("/brands", Brand.class);
    }

    @Test
    void findAllShouldReturnEmptyList() {
        when(restClient.getList("/brands", Brand.class)).thenReturn(List.of());

        List<Brand> result = brandDao.findAll();
        assertTrue(result.isEmpty());
    }

    @Test
    void updateShouldSendPutRequest() {
        Brand brand = new Brand(1L, "Samsung Electronics");

        brandDao.update(brand);
        verify(restClient).put("/brands/1", brand);
    }

    @Test
    void deleteShouldSendDeleteRequest() {
        brandDao.delete(1L);
        verify(restClient).delete("/brands/1");
    }
}
