package org.example.outdated;

import org.example.product.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class MemoryProductDaoTest {

    private MemoryProductDao dao;

    private final Instant createdAt = Instant.parse("2026-01-01T10:00:00Z");

    @BeforeEach
    void setUp() {
        dao = new MemoryProductDao();
    }

    private Product createProduct(String name, BigDecimal price, int stock, Long brandId, Long categoryId, boolean active) {
        return new Product(
                null,
                name,
                "Model X",
                "Test description",
                price,
                stock,
                "Test specs",
                brandId,
                categoryId,
                active,
                createdAt
        );
    }

    private Product addProduct(String name, String price, int stock, Long brandId, Long categoryId, boolean active) {
        return dao.create(createProduct(name, new BigDecimal(price), stock, brandId, categoryId, active));
    }

    // create

    @Test
    void createAssignsId() {
        Product created = addProduct("Phone", "500.00", 10, 1L, 1L, true);

        assertEquals(1L, created.id());
    }

    @Test
    void createIncrementsId() {
        Product first = addProduct("Phone", "500.00", 10, 1L, 1L, true);
        Product second = addProduct("Laptop", "1000.00", 5, 1L, 2L, true);

        assertEquals(1L, first.id());
        assertEquals(2L, second.id());
    }

    @Test
    void createRejectsProductWithExistingId() {
        Product product = createProduct(
                "Phone",
                new BigDecimal("500.00"),
                10,
                1L,
                1L,
                true
        ).withId(10L);
        assertThrows(IllegalArgumentException.class, () -> dao.create(product));
    }

    @Test
    void createRejectsProductWithNegativeId() {
        Product product = createProduct(
                "Phone",
                new BigDecimal("500.00"),
                10,
                1L,
                1L,
                true
        ).withId(-1L);
        assertThrows(IllegalArgumentException.class, () -> dao.create(product));
    }

    // findById

    @Test
    void findByIdReturnsProduct() {
        Product created = addProduct("Phone", "500.00", 10, 1L, 1L, true);
        assertEquals(created, dao.findById(created.id()));
    }

    @Test
    void findByIdThrowsWhenProductDoesNotExist() {
        assertThrows(NoSuchElementException.class, () -> dao.findById(100L));
    }

    @Test
    void findByIdThrowsWhenIdIsNull() {
        assertThrows(NoSuchElementException.class, () -> dao.findById(null));
    }

    // findByName

    @Test
    void findByNameReturnsProduct() {
        Product created = addProduct("Phone", "500.00", 10, 1L, 1L, true);
        assertEquals(created, dao.findByName("Phone"));
    }

    @Test
    void findByNameThrowsWhenProductDoesNotExist() {
        assertThrows(NoSuchElementException.class, () -> dao.findByName("Unknown"));
    }

    // findByCategory

    @Test
    void findByCategoryReturnsMatchingProducts() {
        addProduct("Phone", "500.00", 10, 1L, 1L, true);
        addProduct("Laptop", "1000.00", 5, 1L, 2L, true);

        assertEquals(1, dao.findByCategory(1L).size());
        assertEquals("Phone", dao.findByCategory(1L).get(0).name());
    }

    @Test
    void findByCategoryReturnsEmptyListWhenThereAreNoMatches() {
        addProduct("Phone", "500.00", 10, 1L, 1L, true);
        assertTrue(dao.findByCategory(2L).isEmpty());
    }

    // findByBrand

    @Test
    void findByBrandReturnsMatchingProducts() {
        addProduct("Phone", "500.00", 10, 1L, 1L, true);
        addProduct("Laptop", "1000.00", 5, 2L, 1L, true);

        assertEquals(1, dao.findByBrand(1L).size());
        assertEquals("Phone", dao.findByBrand(1L).get(0).name());
    }

    @Test
    void findByBrandReturnsEmptyListWhenThereAreNoMatches() {
        addProduct("Phone", "500.00", 10, 1L, 1L, true);
        assertTrue(dao.findByBrand(2L).isEmpty());
    }

    // findAllAvailable

    @Test
    void findAllAvailableReturnsOnlyActiveProductsWithStock() {
        addProduct("Phone", "500.00", 10, 1L, 1L, true);
        addProduct("Laptop", "1000.00", 0, 1L, 1L, true);
        addProduct("Tablet", "300.00", 5, 1L, 1L, false);

        assertEquals(1, dao.findAllAvailable().size());
        assertEquals("Phone", dao.findAllAvailable().get(0).name());
    }

    @Test
    void findAllAvailableReturnsEmptyListWhenThereAreNoAvailableProducts() {
        addProduct("Phone", "500.00", 0, 1L, 1L, true);
        addProduct("Laptop", "1000.00", 5, 1L, 1L, false);

        assertTrue(dao.findAllAvailable().isEmpty());
    }

    // findInPriceRange

    @Test
    void findInPriceRangeReturnsProductsWithinInclusiveRange() {
        addProduct("Phone", "500.00", 10, 1L, 1L, true);
        addProduct("Laptop", "1000.00", 5, 1L, 1L, true);
        addProduct("Tablet", "300.00", 5, 1L, 1L, true);

        assertEquals(2, dao.findInPriceRange(new BigDecimal("500.00"), new BigDecimal("1000.00")).size());
    }

    @Test
    void findInPriceRangeReturnsEmptyListWhenThereAreNoMatches() {
        addProduct("Phone", "500.00", 10, 1L, 1L, true);
        assertTrue(dao.findInPriceRange(new BigDecimal("1000.00"), new BigDecimal("2000.00")).isEmpty());
    }

    @Test
    void findInPriceRangeThrowsWhenLowerBoundIsGreaterThanUpperBound() {
        assertThrows(
                IllegalArgumentException.class,
                () -> dao.findInPriceRange(new BigDecimal("10.00"), new BigDecimal("5.00"))
        );
    }

    // findAll

    @Test
    void findAllReturnsAllProducts() {
        addProduct("Phone", "500.00", 10, 1L, 1L, true);
        addProduct("Laptop", "1000.00", 5, 1L, 2L, true);

        assertEquals(2, dao.findAll().size());
    }

    @Test
    void findAllReturnsEmptyListWhenThereAreNoProducts() {
        assertTrue(dao.findAll().isEmpty());
    }

    @Test
    void findAllReturnsUnmodifiableList() {
        addProduct("Phone", "500.00", 10, 1L, 1L, true);
        assertThrows(UnsupportedOperationException.class, () -> dao.findAll().clear());
    }

    // update

    @Test
    void updateReplacesProduct() {
        Product created = addProduct("Phone", "500.00", 10, 1L, 1L, true);
        Product updated = created.withName("New Phone");

        dao.update(updated);
        assertEquals(updated, dao.findById(created.id()));
    }

    @Test
    void updateThrowsWhenProductDoesNotExist() {
        Product product = createProduct("Phone", new BigDecimal("500.00"), 10, 1L, 1L, true).withId(100L);
        assertThrows(NoSuchElementException.class, () -> dao.update(product));
    }

    @Test
    void updateThrowsWhenIdIsNull() {
        Product product = createProduct("Phone", new BigDecimal("500.00"), 10, 1L, 1L, true);
        assertThrows(NoSuchElementException.class, () -> dao.update(product));
    }

    // deactivate

    @Test
    void deactivateSetsActiveToFalse() {
        Product created = addProduct("Phone", "500.00", 10, 1L, 1L, true);
        dao.deactivate(created.id());
        assertFalse(dao.findById(created.id()).active());
    }

    @Test
    void deactivateThrowsWhenProductDoesNotExist() {
        assertThrows(NoSuchElementException.class, () -> dao.deactivate(100L));
    }

    @Test
    void deactivateThrowsWhenIdIsNull() {
        assertThrows(NoSuchElementException.class, () -> dao.deactivate(null));
    }

    // reactivate

    @Test
    void reactivateSetsActiveToTrue() {
        Product created = addProduct("Phone", "500.00", 10, 1L, 1L, false);
        dao.reactivate(created.id());
        assertTrue(dao.findById(created.id()).active());
    }

    @Test
    void reactivateThrowsWhenProductDoesNotExist() {
        assertThrows(NoSuchElementException.class, () -> dao.reactivate(100L));
    }

    @Test
    void reactivateThrowsWhenIdIsNull() {
        assertThrows(NoSuchElementException.class, () -> dao.reactivate(null));
    }
}
