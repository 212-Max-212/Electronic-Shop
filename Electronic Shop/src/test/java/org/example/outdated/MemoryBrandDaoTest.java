package org.example.outdated;

import org.example.brand.Brand;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class MemoryBrandDaoTest {

    private MemoryBrandDao dao;

    @BeforeEach
    void setUp() {
        dao = new MemoryBrandDao();
    }

    private Brand createBrand(String name) {
        return new Brand(null, name);
    }

    private Brand addBrand(String name) {
        return dao.create(createBrand(name));
    }

    // create

    @Test
    void createAssignsId() {
        Brand created = addBrand("Samsung");
        assertEquals(1L, created.id());
    }

    @Test
    void createIncrementsId() {
        Brand first = addBrand("Samsung");
        Brand second = addBrand("Apple");

        assertEquals(1L, first.id());
        assertEquals(2L, second.id());
    }

    @Test
    void createRejectsBrandWithExistingId() {
        Brand brand = createBrand("Samsung").withId(10L);
        assertThrows(IllegalArgumentException.class, () -> dao.create(brand));
    }

    // findById

    @Test
    void findByIdReturnsBrand() {
        Brand created = addBrand("Samsung");
        assertEquals(created, dao.findById(created.id()));
    }

    @Test
    void findByIdThrowsWhenBrandDoesNotExist() {
        assertThrows(NoSuchElementException.class, () -> dao.findById(100L));
    }

    @Test
    void findByIdThrowsWhenIdIsNull() {
        assertThrows(NoSuchElementException.class, () -> dao.findById(null));
    }

    // findByName

    @Test
    void findByNameReturnsBrand() {
        Brand created = addBrand("Samsung");
        assertEquals(created, dao.findByName("Samsung"));
    }

    @Test
    void findByNameThrowsWhenBrandDoesNotExist() {
        assertThrows(NoSuchElementException.class, () -> dao.findByName("Unknown"));
    }

    // findAll

    @Test
    void findAllReturnsAllBrands() {
        addBrand("Samsung");
        addBrand("Apple");

        assertEquals(2, dao.findAll().size());
    }

    @Test
    void findAllReturnsEmptyListWhenThereAreNoBrands() {
        assertTrue(dao.findAll().isEmpty());
    }

    @Test
    void findAllReturnsUnmodifiableList() {
        addBrand("Samsung");
        assertThrows(UnsupportedOperationException.class, () -> dao.findAll().clear());
    }

    // update

    @Test
    void updateReplacesBrand() {
        Brand created = addBrand("Samsung");
        Brand updated = created.withName("Samsung Electronics");

        dao.update(updated);
        assertEquals(updated, dao.findById(created.id()));
    }

    @Test
    void updateThrowsWhenBrandDoesNotExist() {
        Brand brand = createBrand("Samsung").withId(100L);
        assertThrows(NoSuchElementException.class, () -> dao.update(brand));
    }

    @Test
    void updateThrowsWhenIdIsNull() {
        Brand brand = createBrand("Samsung");
        assertThrows(NoSuchElementException.class, () -> dao.update(brand));
    }

    // delete

    @Test
    void deleteRemovesBrand() {
        Brand created = addBrand("Samsung");

        dao.delete(created.id());
        assertThrows(NoSuchElementException.class, () -> dao.findById(created.id()));
    }

    @Test
    void deleteThrowsWhenBrandDoesNotExist() {
        assertThrows(NoSuchElementException.class, () -> dao.delete(100L));
    }

    @Test
    void deleteThrowsWhenIdIsNull() {
        assertThrows(NoSuchElementException.class, () -> dao.delete(null));
    }
}
