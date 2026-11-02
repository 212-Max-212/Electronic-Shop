package org.example.product;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryProductDaoTest {

    private InMemoryProductDao dao;

    private final Instant createdAt = Instant.parse("2026-01-01T10:00:00Z");

    @BeforeEach
    void setUp() {
        dao = new InMemoryProductDao();
    }

    private Product createProduct(
            String name,
            BigDecimal price,
            int stock,
            Long brandId,
            Long categoryId,
            boolean active
    ) {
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

    private Product addProduct(
            String name,
            String price,
            int stock,
            Long brandId,
            Long categoryId,
            boolean active
    ) {
        return dao.create(createProduct(
                name, new BigDecimal(price), stock,
                brandId, categoryId, active
        ));
    }

    // CREATE

    @Test
    void createShouldAssignId() {
        Product product = createProduct(
                "Laptop", new BigDecimal("999.99"),
                10, 1L, 1L, true
        );

        Product created = dao.create(product);

        assertEquals(1L, created.id());
        assertEquals(product.name(), created.name());
    }

    @Test
    void createShouldIncrementIds() {
        Product first = addProduct("Laptop", "999.99", 10, 1L, 1L, true);
        Product second = addProduct("Mouse", "29.99", 20, 1L, 2L, true);

        assertEquals(1L, first.id());
        assertEquals(2L, second.id());
    }

    @Test
    void createShouldRejectProductWithExistingId() {
        Product product = createProduct(
                "Laptop", new BigDecimal("999.99"),
                10, 1L, 1L, true
        ).withId(100L);

        assertThrows(IllegalArgumentException.class,
                () -> dao.create(product));
    }

    @Test
    void createShouldRejectProductWithNegativeId() {
        Product product = createProduct(
                "Laptop", new BigDecimal("999.99"),
                10, 1L, 1L, true
        ).withId(-1L);

        assertThrows(IllegalArgumentException.class,
                () -> dao.create(product));
    }

    // FIND BY ID

    @Test
    void findByIdShouldReturnProduct() {
        Product created = addProduct(
                "Laptop", "999.99", 10, 1L, 1L, true
        );

        assertEquals(created, dao.findById(created.id()));
    }

    @Test
    void findByIdShouldThrowWhenProductDoesNotExist() {
        assertThrows(NoSuchElementException.class,
                () -> dao.findById(100L));
    }

    @Test
    void findByIdShouldThrowWhenIdIsNull() {
        assertThrows(NoSuchElementException.class,
                () -> dao.findById(null));
    }

    // FIND BY NAME

    @Test
    void findByNameShouldReturnProduct() {
        Product created = addProduct(
                "Laptop", "999.99", 10, 1L, 1L, true
        );

        assertEquals(created, dao.findByName("Laptop"));
    }

    @Test
    void findByNameShouldThrowWhenProductDoesNotExist() {
        assertThrows(NoSuchElementException.class,
                () -> dao.findByName("Unknown"));
    }

    @Test
    void findByNameShouldThrowWhenNameIsNull() {
        assertThrows(NoSuchElementException.class,
                () -> dao.findByName(null));
    }

    // FIND BY CATEGORY

    @Test
    void findByCategoryShouldReturnMatchingProducts() {
        addProduct("Laptop", "999.99", 10, 1L, 1L, true);
        addProduct("Mouse", "29.99", 20, 1L, 2L, true);
        addProduct("Keyboard", "59.99", 15, 2L, 1L, true);

        List<Product> result = dao.findByCategory(1L);

        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(p -> p.categoryId().equals(1L)));
    }

    @Test
    void findByCategoryShouldReturnEmptyListWhenNoMatches() {
        addProduct("Laptop", "999.99", 10, 1L, 1L, true);

        assertTrue(dao.findByCategory(99L).isEmpty());
    }

    // FIND BY BRAND

    @Test
    void findByBrandShouldReturnMatchingProducts() {
        addProduct("Laptop", "999.99", 10, 1L, 1L, true);
        addProduct("Mouse", "29.99", 20, 1L, 2L, true);
        addProduct("Keyboard", "59.99", 15, 2L, 1L, true);

        List<Product> result = dao.findByBrand(1L);

        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(p -> p.brandId().equals(1L)));
    }

    @Test
    void findByBrandShouldReturnEmptyListWhenNoMatches() {
        assertTrue(dao.findByBrand(99L).isEmpty());
    }

    // FIND ALL AVAILABLE

    @Test
    void findAllAvailableShouldReturnOnlyActiveProductsInStock() {
        addProduct("Laptop", "999.99", 10, 1L, 1L, true);
        addProduct("Mouse", "29.99", 0, 1L, 1L, true);
        addProduct("Keyboard", "59.99", 10, 1L, 1L, false);
        addProduct("Monitor", "199.99", 5, 1L, 1L, true);

        List<Product> result = dao.findAllAvailable();

        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(
                p -> p.active() && p.stock() > 0
        ));
    }

    @Test
    void findAllAvailableShouldReturnEmptyListWhenNoProductsAvailable() {
        addProduct("Laptop", "999.99", 0, 1L, 1L, true);

        assertTrue(dao.findAllAvailable().isEmpty());
    }

    // FIND IN PRICE RANGE

    @Test
    void findInPriceRangeShouldReturnProductsWithinRange() {
        addProduct("Mouse", "29.99", 10, 1L, 1L, true);
        addProduct("Keyboard", "59.99", 10, 1L, 1L, true);
        addProduct("Monitor", "199.99", 10, 1L, 1L, true);

        List<Product> result = dao.findInPriceRange(
                new BigDecimal("29.99"),
                new BigDecimal("59.99")
        );

        assertEquals(2, result.size());
    }

    @Test
    void findInPriceRangeShouldIncludeBoundaryPrices() {
        addProduct("Mouse", "10.00", 10, 1L, 1L, true);
        addProduct("Keyboard", "20.00", 10, 1L, 1L, true);
        addProduct("Monitor", "30.00", 10, 1L, 1L, true);

        List<Product> result = dao.findInPriceRange(
                new BigDecimal("10.00"),
                new BigDecimal("30.00")
        );

        assertEquals(3, result.size());
    }

    @Test
    void findInPriceRangeShouldReturnEmptyListWhenNoMatches() {
        addProduct("Mouse", "10.00", 10, 1L, 1L, true);

        List<Product> result = dao.findInPriceRange(
                new BigDecimal("20.00"),
                new BigDecimal("30.00")
        );

        assertTrue(result.isEmpty());
    }

    @Test
    void findInPriceRangeShouldThrowWhenLowerPriceIsGreater() {
        assertThrows(IllegalArgumentException.class,
                () -> dao.findInPriceRange(
                        new BigDecimal("100"),
                        new BigDecimal("50")
                ));
    }

    // FIND ALL

    @Test
    void findAllShouldReturnAllProducts() {
        addProduct("Laptop", "999.99", 10, 1L, 1L, true);
        addProduct("Mouse", "29.99", 20, 1L, 2L, true);

        assertEquals(2, dao.findAll().size());
    }

    @Test
    void findAllShouldReturnImmutableList() {
        addProduct("Laptop", "999.99", 10, 1L, 1L, true);

        assertThrows(UnsupportedOperationException.class,
                () -> dao.findAll().clear());
    }

    // UPDATE

    @Test
    void updateShouldReplaceExistingProduct() {
        Product created = addProduct(
                "Laptop", "999.99", 10, 1L, 1L, true
        );

        Product updated = created.withPrice(new BigDecimal("899.99"))
                .withStock(5);

        dao.update(updated);

        assertEquals(updated, dao.findById(created.id()));
    }

    @Test
    void updateShouldThrowWhenProductDoesNotExist() {
        Product product = createProduct(
                "Laptop", new BigDecimal("999.99"),
                10, 1L, 1L, true
        ).withId(100L);

        assertThrows(NoSuchElementException.class,
                () -> dao.update(product));
    }

    @Test
    void updateShouldThrowWhenIdIsNull() {
        Product product = createProduct(
                "Laptop", new BigDecimal("999.99"),
                10, 1L, 1L, true
        );

        assertThrows(NoSuchElementException.class,
                () -> dao.update(product));
    }

    // DEACTIVATE

    @Test
    void deactivateShouldSetActiveToFalse() {
        Product created = addProduct(
                "Laptop", "999.99", 10, 1L, 1L, true
        );

        dao.deactivate(created.id());

        assertFalse(dao.findById(created.id()).active());
    }

    @Test
    void deactivateShouldDoNothingWhenProductDoesNotExist() {
        assertDoesNotThrow(() -> dao.deactivate(100L));
    }

    @Test
    void deactivateShouldDoNothingWhenIdIsNull() {
        assertDoesNotThrow(() -> dao.deactivate(null));
    }
}