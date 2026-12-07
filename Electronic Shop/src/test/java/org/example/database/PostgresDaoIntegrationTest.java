package org.example.database;

import org.example.brand.Brand;
import org.example.brand.PostgresBrandDao;
import org.example.category.Category;
import org.example.category.PostgresCategoryDao;
import org.example.product.PostgresProductDao;
import org.example.product.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
class PostgresDaoIntegrationTest {

    @Container
    private static final PostgreSQLContainer<?> POSTGRES =
            new PostgreSQLContainer<>("postgres:16-alpine");

    private JdbcTemplate jdbc;
    private PostgresBrandDao brandDao;
    private PostgresCategoryDao categoryDao;
    private PostgresProductDao productDao;

    @BeforeEach
    void setUpDatabase() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource(
                POSTGRES.getJdbcUrl(),
                POSTGRES.getUsername(),
                POSTGRES.getPassword()
        );
        dataSource.setDriverClassName("org.postgresql.Driver");

        jdbc = new JdbcTemplate(dataSource);
        createSchema();

        brandDao = new PostgresBrandDao(jdbc);
        categoryDao = new PostgresCategoryDao(jdbc);
        productDao = new PostgresProductDao(jdbc);
    }

    private void createSchema() {
        // Recreate only the small schema used by these tests; Testcontainers keeps it isolated.
        jdbc.execute("DROP TABLE IF EXISTS product");
        jdbc.execute("DROP TABLE IF EXISTS category");
        jdbc.execute("DROP TABLE IF EXISTS brand");

        jdbc.execute("""
                CREATE TABLE brand (
                    id BIGSERIAL PRIMARY KEY,
                    name VARCHAR(150) NOT NULL UNIQUE
                )
                """);

        jdbc.execute("""
                CREATE TABLE category (
                    id BIGSERIAL PRIMARY KEY,
                    name VARCHAR(150) NOT NULL,
                    parent_id BIGINT REFERENCES category(id)
                )
                """);

        jdbc.execute("""
                CREATE TABLE product (
                    id BIGSERIAL PRIMARY KEY,
                    name VARCHAR(200) NOT NULL,
                    model VARCHAR(200),
                    description TEXT,
                    price NUMERIC(12, 2) NOT NULL,
                    stock INTEGER NOT NULL DEFAULT 0,
                    specs JSONB,
                    brand_id BIGINT REFERENCES brand(id),
                    category_id BIGINT REFERENCES category(id),
                    active BOOLEAN NOT NULL DEFAULT TRUE,
                    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
                )
                """);
    }

    @Test
    void brandDaoSupportsCrudAndMissingRows() {
        Brand created = brandDao.create(new Brand(null, "Logitech"));

        assertNotNull(created.id());
        assertEquals("Logitech", brandDao.findById(created.id()).name());
        assertEquals(created.id(), brandDao.findByName("Logitech").id());
        assertEquals(1, brandDao.findAll().size());

        Brand updated = created.withName("Logitech G");
        brandDao.update(updated);
        assertEquals("Logitech G", brandDao.findById(created.id()).name());

        brandDao.delete(created.id());
        assertTrue(brandDao.findAll().isEmpty());
        assertThrows(NoSuchElementException.class, () -> brandDao.findById(created.id()));
        assertThrows(NoSuchElementException.class, () -> brandDao.delete(created.id()));
    }

    @Test
    void brandDaoRejectsInvalidCreateAndUpdateArguments() {
        assertThrows(IllegalArgumentException.class, () -> brandDao.create(null));
        assertThrows(
                IllegalArgumentException.class,
                () -> brandDao.create(new Brand(12L, "Already persisted"))
        );
        assertThrows(IllegalArgumentException.class, () -> brandDao.update(new Brand(null, "No id")));
    }

    @Test
    void categoryDaoSupportsHierarchyQueriesAndCrud() {
        Category root = categoryDao.create(new Category(null, "Electronics", null));
        Category child = categoryDao.create(new Category(null, "Laptops", root.id()));

        assertEquals(root.id(), categoryDao.findParentCategory(child).id());
        assertEquals(child.id(), categoryDao.findByName("Laptops").id());
        assertEquals(1, categoryDao.findByParentId(root.id()).size());
        assertEquals(1, categoryDao.findRootCategories().size());
        assertEquals(2, categoryDao.findAll().size());

        Category renamed = child.withName("Notebooks");
        categoryDao.update(renamed);
        assertEquals("Notebooks", categoryDao.findById(child.id()).name());

        assertThrows(IllegalStateException.class, () -> categoryDao.delete(root.id()));
        categoryDao.delete(child.id());
        categoryDao.delete(root.id());

        assertTrue(categoryDao.findAll().isEmpty());
        assertThrows(NoSuchElementException.class, () -> categoryDao.findById(root.id()));
    }

    @Test
    void categoryDaoRejectsInvalidParentAndMissingRows() {
        assertThrows(IllegalArgumentException.class, () -> categoryDao.create(null));
        assertThrows(
                IllegalArgumentException.class,
                () -> categoryDao.create(new Category(10L, "Existing id", null))
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> categoryDao.update(new Category(1L, "Self parent", 1L))
        );
        assertThrows(NoSuchElementException.class, () -> categoryDao.findById(999L));
        assertThrows(NoSuchElementException.class, () -> categoryDao.delete(999L));
        assertThrows(
                NoSuchElementException.class,
                () -> categoryDao.findParentCategory(new Category(1L, "Root", null))
        );
    }

    @Test
    void productDaoSupportsCrudFiltersAndActiveStatus() {
        Brand brand = brandDao.create(new Brand(null, "Samsung"));
        Category category = categoryDao.create(new Category(null, "Phones", null));

        Product created = productDao.create(product(
                "Galaxy S25", new BigDecimal("899.99"), 5, true, brand.id(), category.id()
        ));

        assertNotNull(created.id());
        assertNotNull(created.createdAt());

        assertEquals("Galaxy S25", productDao.findById(created.id()).name());
        assertEquals(created.id(), productDao.findByName("Galaxy S25").id());
        assertEquals(1, productDao.findByBrand(brand.id()).size());
        assertEquals(1, productDao.findByCategory(category.id()).size());
        assertEquals(1, productDao.findAllAvailable().size());
        assertEquals(1, productDao.findInPriceRange(new BigDecimal("800.00"), new BigDecimal("900.00")).size());
        assertEquals(1, productDao.findAll().size());

        Product updated = created.withName("Galaxy S25 Ultra");
        productDao.update(updated);
        assertEquals("Galaxy S25 Ultra", productDao.findById(created.id()).name());

        productDao.deactivate(created.id());
        assertFalse(productDao.findById(created.id()).active());
        assertTrue(productDao.findAllAvailable().isEmpty());

        productDao.reactivate(created.id());
        assertTrue(productDao.findById(created.id()).active());
        assertEquals(1, productDao.findAllAvailable().size());
    }

    @Test
    void productDaoFiltersOutInactiveAndOutOfStockProducts() {
        Product inactive = product("Inactive", new BigDecimal("20.00"), 10, false, null, null);
        Product outOfStock = product("Out of stock", new BigDecimal("30.00"), 0, true, null, null);

        productDao.create(inactive);
        productDao.create(outOfStock);

        assertTrue(productDao.findAllAvailable().isEmpty());
    }

    @Test
    void productDaoRejectsInvalidRangesAndMissingRows() {
        assertThrows(IllegalArgumentException.class, () -> productDao.create(null));
        assertThrows(
                IllegalArgumentException.class,
                () -> productDao.findInPriceRange(new BigDecimal("20"), new BigDecimal("10"))
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> productDao.findInPriceRange(null, new BigDecimal("10"))
        );
        assertThrows(NoSuchElementException.class, () -> productDao.findById(999L));
        assertThrows(NoSuchElementException.class, () -> productDao.findByName("Missing"));
        assertThrows(NoSuchElementException.class, () -> productDao.deactivate(999L));
        assertThrows(NoSuchElementException.class, () -> productDao.reactivate(999L));
        assertThrows(
                IllegalArgumentException.class,
                () -> productDao.update(product(null, "No id"))
        );
    }

    private Product product(String name, BigDecimal price, int stock, boolean active, Long brandId, Long categoryId) {
        return new Product(
                null,
                name,
                "Model X",
                "Integration test product",
                price,
                stock,
                "{\"color\":\"black\"}",
                brandId,
                categoryId,
                active,
                null
        );
    }

    private Product product(Long id, String name) {
        return new Product(
                id,
                name,
                "Model X",
                "Integration test product",
                new BigDecimal("10.00"),
                1,
                "{}",
                null,
                null,
                true,
                null
        );
    }
}
