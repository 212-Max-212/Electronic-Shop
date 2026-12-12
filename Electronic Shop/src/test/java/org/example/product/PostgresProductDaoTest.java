package org.example.product;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
class PostgresProductDaoTest {

    @Container
    static final PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16-alpine");

    private PostgresProductDao dao;

    @BeforeEach
    void setUp() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setDriverClassName("org.postgresql.Driver");
        dataSource.setUrl(postgres.getJdbcUrl());
        dataSource.setUsername(postgres.getUsername());
        dataSource.setPassword(postgres.getPassword());

        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);

        jdbcTemplate.execute("DROP TABLE IF EXISTS product");
        jdbcTemplate.execute("""
                CREATE TABLE product (
                    id BIGSERIAL PRIMARY KEY,
                    name VARCHAR(100) NOT NULL,
                    model VARCHAR(100),
                    description TEXT,
                    price NUMERIC(12, 2),
                    stock INTEGER NOT NULL,
                    specs JSONB,
                    brand_id BIGINT,
                    category_id BIGINT,
                    active BOOLEAN NOT NULL DEFAULT TRUE,
                    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
                )
                """);

        dao = new PostgresProductDao(jdbcTemplate);
    }

    private Product createProduct(
            String name,
            String model,
            BigDecimal price,
            int stock,
            Long brandId,
            Long categoryId,
            boolean active
    ) {
        return new Product(
                null,
                name,
                model,
                "Test description",
                price,
                stock,
                "{\"color\":\"black\"}",
                brandId,
                categoryId,
                active,
                null
        );
    }

    private Product insertProduct(
            String name,
            BigDecimal price,
            int stock,
            Long brandId,
            Long categoryId,
            boolean active
    ) {
        return dao.create(createProduct(
                name,
                "Model",
                price,
                stock,
                brandId,
                categoryId,
                active
        ));
    }

    @Test
    void createShouldSaveProduct() {
        Product input = createProduct(
                "Phone",
                "Model X",
                new BigDecimal("499.99"),
                10,
                1L,
                2L,
                true
        );

        Product result = dao.create(input);

        assertNotNull(result.id());
        assertEquals("Phone", result.name());
        assertEquals("Model X", result.model());
        assertEquals("Test description", result.description());
        assertEquals(0, new BigDecimal("499.99").compareTo(result.price()));
        assertEquals(10, result.stock());
        assertEquals("{\"color\": \"black\"}", result.specs());
        assertEquals(1L, result.brandId());
        assertEquals(2L, result.categoryId());
        assertTrue(result.active());
        assertNotNull(result.createdAt());
    }

    @Test
    void createShouldGenerateDifferentIds() {
        Product first = insertProduct("Phone", new BigDecimal("499.99"), 10, 1L, 1L, true);
        Product second = insertProduct("Laptop", new BigDecimal("999.99"), 5, 1L, 2L, true);

        assertNotEquals(first.id(), second.id());
    }

    @Test
    void createShouldRejectNullProduct() {
        assertThrows(IllegalArgumentException.class, () -> dao.create(null));
    }

    @Test
    void findByIdShouldReturnProduct() {
        Product created = insertProduct("Phone", new BigDecimal("499.99"), 10, 1L, 1L, true);
        Product result = dao.findById(created.id());

        assertEquals(created.id(), result.id());
        assertEquals(created.name(), result.name());
        assertEquals(0, created.price().compareTo(result.price()));
    }

    @Test
    void findByIdShouldThrowWhenProductDoesNotExist() {
        assertThrows(NoSuchElementException.class, () -> dao.findById(999L));
    }

    @Test
    void findByNameShouldReturnProduct() {
        insertProduct("Phone", new BigDecimal("499.99"), 10, 1L, 1L, true);
        Product result = dao.findByName("Phone");
        assertEquals("Phone", result.name());
    }

    @Test
    void findByNameShouldThrowWhenProductDoesNotExist() {
        assertThrows(NoSuchElementException.class, () -> dao.findByName("Unknown"));
    }

    @Test
    void findByCategoryShouldReturnMatchingProducts() {
        insertProduct("Phone", new BigDecimal("499.99"), 10, 1L, 1L, true);
        insertProduct("Laptop", new BigDecimal("999.99"), 5, 1L, 2L, true);
        insertProduct("Tablet", new BigDecimal("299.99"), 8, 2L, 1L, true);

        List<Product> result = dao.findByCategory(1L);

        assertEquals(2, result.size());
        assertEquals(List.of("Phone", "Tablet"), result.stream().map(Product::name).toList());
    }

    @Test
    void findByCategoryShouldReturnEmptyListWhenNoMatches() {
        assertTrue(dao.findByCategory(999L).isEmpty());
    }

    @Test
    void findByBrandShouldReturnMatchingProducts() {
        insertProduct("Phone", new BigDecimal("499.99"), 10, 1L, 1L, true);
        insertProduct("Laptop", new BigDecimal("999.99"), 5, 1L, 2L, true);
        insertProduct("Tablet", new BigDecimal("299.99"), 8, 2L, 1L, true);

        List<Product> result = dao.findByBrand(1L);

        assertEquals(2, result.size());
        assertEquals(List.of("Laptop", "Phone"), result.stream().map(Product::name).toList());
    }

    @Test
    void findByBrandShouldReturnEmptyListWhenNoMatches() {
        assertTrue(dao.findByBrand(999L).isEmpty());
    }

    @Test
    void findAllAvailableShouldReturnOnlyActiveProductsWithStock() {
        insertProduct("Phone", new BigDecimal("499.99"), 10, 1L, 1L, true);
        insertProduct("Laptop", new BigDecimal("999.99"), 0, 1L, 2L, true);
        insertProduct("Tablet", new BigDecimal("299.99"), 5, 2L, 1L, false);

        List<Product> result = dao.findAllAvailable();

        assertEquals(1, result.size());
        assertEquals("Phone", result.getFirst().name());
    }

    @Test
    void findAllAvailableShouldReturnEmptyListWhenNoProductsAvailable() {
        insertProduct("Laptop", new BigDecimal("999.99"), 0, 1L, 1L, true);
        insertProduct("Tablet", new BigDecimal("299.99"), 5, 1L, 1L, false);

        assertTrue(dao.findAllAvailable().isEmpty());
    }

    @Test
    void findInPriceRangeShouldReturnProductsWithinRange() {
        insertProduct("Phone", new BigDecimal("499.99"), 10, 1L, 1L, true);
        insertProduct("Laptop", new BigDecimal("999.99"), 5, 1L, 2L, true);
        insertProduct("Tablet", new BigDecimal("299.99"), 8, 2L, 1L, true);

        List<Product> result = dao.findInPriceRange(new BigDecimal("400.00"), new BigDecimal("1000.00"));

        assertEquals(2, result.size());
        assertEquals(List.of("Phone", "Laptop"), result.stream().map(Product::name).toList());
    }

    @Test
    void findInPriceRangeShouldIncludeBoundaryPrices() {
        insertProduct("Phone", new BigDecimal("500.00"), 10, 1L, 1L, true);
        insertProduct("Laptop", new BigDecimal("1000.00"), 5, 1L, 2L, true);

        List<Product> result = dao.findInPriceRange(new BigDecimal("500.00"), new BigDecimal("1000.00"));
        assertEquals(2, result.size());
    }

    @Test
    void findInPriceRangeShouldRejectNullLowerPrice() {
        assertThrows(
                IllegalArgumentException.class, () -> dao.findInPriceRange(null, new BigDecimal("100.00"))
        );
    }

    @Test
    void findInPriceRangeShouldRejectNullUpperPrice() {
        assertThrows(
                IllegalArgumentException.class, () -> dao.findInPriceRange(new BigDecimal("100.00"), null)
        );
    }

    @Test
    void findInPriceRangeShouldRejectInvalidRange() {
        assertThrows(
                IllegalArgumentException.class,
                () -> dao.findInPriceRange(new BigDecimal("200.00"), new BigDecimal("100.00"))
        );
    }

    @Test
    void findAllShouldReturnProductsWithLimitAndOffset() {
        insertProduct("Phone", new BigDecimal("499.99"), 10, 1L, 1L, true);
        insertProduct("Laptop", new BigDecimal("999.99"), 5, 1L, 2L, true);
        insertProduct("Tablet", new BigDecimal("299.99"), 8, 2L, 1L, true);

        List<Product> result = dao.findAll(2, 1);

        assertEquals(2, result.size());
        assertEquals(List.of(2L, 3L), result.stream().map(Product::id).toList());
    }

    @Test
    void findAllShouldRejectZeroLimit() {
        assertThrows(IllegalArgumentException.class, () -> dao.findAll(0, 0));
    }

    @Test
    void findAllShouldRejectNegativeLimit() {
        assertThrows(IllegalArgumentException.class, () -> dao.findAll(-1, 0));
    }

    @Test
    void findAllShouldRejectNegativeOffset() {
        assertThrows(IllegalArgumentException.class, () -> dao.findAll(10, -1));
    }

    @Test
    void countAllShouldReturnNumberOfProducts() {
        insertProduct("Phone", new BigDecimal("499.99"), 10, 1L, 1L, true);
        insertProduct("Laptop", new BigDecimal("999.99"), 5, 1L, 2L, true);

        assertEquals(2L, dao.countAll());
    }

    @Test
    void countAllShouldReturnZeroWhenTableIsEmpty() {
        assertEquals(0L, dao.countAll());
    }

    @Test
    void updateShouldModifyProduct() {
        Product created = insertProduct("Phone", new BigDecimal("499.99"), 10, 1L, 1L, true);

        Product updated = created
                .withName("New Phone")
                .withModel("Model Y")
                .withDescription("Updated description")
                .withPrice(new BigDecimal("599.99"))
                .withStock(20)
                .withSpecs("{\"color\":\"white\"}")
                .withBrandId(2L)
                .withCategoryId(3L)
                .withActive(false);

        dao.update(updated);
        Product result = dao.findById(created.id());

        assertEquals("New Phone", result.name());
        assertEquals("Model Y", result.model());
        assertEquals("Updated description", result.description());
        assertEquals(0, new BigDecimal("599.99").compareTo(result.price()));
        assertEquals(20, result.stock());
        assertEquals(2L, result.brandId());
        assertEquals(3L, result.categoryId());
        assertFalse(result.active());
    }

    @Test
    void updateShouldRejectNullProduct() {
        assertThrows(IllegalArgumentException.class, () -> dao.update(null));
    }

    @Test
    void updateShouldRejectProductWithoutId() {
        Product product = createProduct(
                "Phone", "Model", new BigDecimal("499.99"), 10, 1L, 1L, true
        );

        assertThrows(IllegalArgumentException.class, () -> dao.update(product));
    }

    @Test
    void updateShouldThrowWhenProductDoesNotExist() {
        Product product = new Product(
                999L,
                "Phone",
                "Model",
                "Description",
                new BigDecimal("499.99"),
                10,
                "{\"color\":\"black\"}",
                1L,
                1L,
                true,
                Instant.now()
        );

        assertThrows(NoSuchElementException.class, () -> dao.update(product));
    }

    @Test
    void deactivateShouldSetActiveToFalse() {
        Product created = insertProduct("Phone", new BigDecimal("499.99"), 10, 1L, 1L, true);

        dao.deactivate(created.id());
        assertFalse(dao.findById(created.id()).active());
    }

    @Test
    void deactivateShouldRejectNullId() {
        assertThrows(IllegalArgumentException.class, () -> dao.deactivate(null));
    }

    @Test
    void deactivateShouldThrowWhenProductDoesNotExist() {
        assertThrows(NoSuchElementException.class, () -> dao.deactivate(999L));
    }

    @Test
    void reactivateShouldSetActiveToTrue() {
        Product created = insertProduct("Phone", new BigDecimal("499.99"), 10, 1L, 1L, false);

        dao.reactivate(created.id());
        assertTrue(dao.findById(created.id()).active());
    }

    @Test
    void reactivateShouldRejectNullId() {
        assertThrows(IllegalArgumentException.class, () -> dao.reactivate(null));
    }

    @Test
    void reactivateShouldThrowWhenProductDoesNotExist() {
        assertThrows(NoSuchElementException.class, () -> dao.reactivate(999L));
    }
}
