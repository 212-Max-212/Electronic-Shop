package org.example.brand;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
class PostgresBrandDaoTest {

    @Container
    static final PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16-alpine")
                    .withDatabaseName("test_db")
                    .withUsername("test")
                    .withPassword("test");

    private PostgresBrandDao brandDao;

    @BeforeEach
    void setUp() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setDriverClassName("org.postgresql.Driver");
        dataSource.setUrl(postgres.getJdbcUrl());
        dataSource.setUsername(postgres.getUsername());
        dataSource.setPassword(postgres.getPassword());

        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        brandDao = new PostgresBrandDao(jdbcTemplate);

        jdbcTemplate.execute("DROP TABLE IF EXISTS brand CASCADE");

        jdbcTemplate.execute("""
                CREATE TABLE brand (
                    id BIGSERIAL PRIMARY KEY,
                    name VARCHAR(100) NOT NULL UNIQUE
                )
                """);
    }

    private Brand createTestBrand(String name) {
        return new Brand(null, name);
    }

    @Test
    void createShouldSaveBrandAndGenerateId() {
        Brand created = brandDao.create(createTestBrand("Samsung"));

        assertNotNull(created.id());
        assertEquals("Samsung", created.name());

        Brand found = brandDao.findById(created.id());
        assertEquals(created, found);
    }

    @Test
    void createShouldAllowZeroId() {
        Brand created = brandDao.create(new Brand(0L, "Apple"));

        assertNotNull(created.id());
        assertEquals("Apple", created.name());
    }

    @Test
    void createShouldRejectNullBrand() {
        assertThrows(IllegalArgumentException.class, () -> brandDao.create(null));
    }

    @Test
    void createShouldRejectBrandWithExistingId() {
        Brand brand = new Brand(10L, "Samsung");
        assertThrows(IllegalArgumentException.class, () -> brandDao.create(brand));
    }

    @Test
    void createShouldRejectDuplicateName() {
        brandDao.create(createTestBrand("Samsung"));
        assertThrows(org.springframework.dao.DuplicateKeyException.class, () -> brandDao.create(createTestBrand("Samsung")));
    }

    @Test
    void findByIdShouldReturnExistingBrand() {
        Brand created = brandDao.create(createTestBrand("Samsung"));

        Brand found = brandDao.findById(created.id());
        assertEquals(created, found);
    }

    @Test
    void findByIdShouldThrowWhenBrandDoesNotExist() {
        assertThrows(NoSuchElementException.class, () -> brandDao.findById(999L));
    }

    @Test
    void findByNameShouldReturnExistingBrand() {
        Brand created = brandDao.create(createTestBrand("Apple"));

        Brand found = brandDao.findByName("Apple");
        assertEquals(created, found);
    }

    @Test
    void findByNameShouldThrowWhenBrandDoesNotExist() {
        assertThrows(NoSuchElementException.class, () -> brandDao.findByName("Unknown"));
    }

    @Test
    void findAllShouldReturnBrandsOrderedByName() {
        brandDao.create(createTestBrand("Samsung"));
        brandDao.create(createTestBrand("Apple"));
        brandDao.create(createTestBrand("Lenovo"));

        List<Brand> brands = brandDao.findAll();

        assertEquals(3, brands.size());
        assertEquals(List.of("Apple", "Lenovo", "Samsung"), brands.stream().map(Brand::name).toList());
    }

    @Test
    void findAllShouldReturnEmptyListWhenNoBrandsExist() {
        List<Brand> brands = brandDao.findAll();

        assertNotNull(brands);
        assertTrue(brands.isEmpty());
    }

    @Test
    void updateShouldChangeBrandName() {
        Brand created = brandDao.create(createTestBrand("Samsung"));

        brandDao.update(created.withName("Samsung Electronics"));
        Brand updated = brandDao.findById(created.id());

        assertEquals("Samsung Electronics", updated.name());
    }

    @Test
    void updateShouldRejectNullBrand() {
        assertThrows(IllegalArgumentException.class, () -> brandDao.update(null));
    }

    @Test
    void updateShouldRejectBrandWithoutId() {
        Brand brand = createTestBrand("Samsung");
        assertThrows(IllegalArgumentException.class, () -> brandDao.update(brand));
    }

    @Test
    void updateShouldRejectBrandWithZeroId() {
        Brand brand = new Brand(0L, "Samsung");
        assertThrows(IllegalArgumentException.class, () -> brandDao.update(brand));
    }

    @Test
    void updateShouldThrowWhenBrandDoesNotExist() {
        Brand brand = new Brand(999L, "Samsung");
        assertThrows(NoSuchElementException.class, () -> brandDao.update(brand));
    }

    @Test
    void deleteShouldRemoveBrand() {
        Brand created = brandDao.create(createTestBrand("Samsung"));

        brandDao.delete(created.id());
        assertThrows(NoSuchElementException.class, () -> brandDao.findById(created.id()));
    }

    @Test
    void deleteShouldThrowWhenBrandDoesNotExist() {
        assertThrows(NoSuchElementException.class, () -> brandDao.delete(999L));
    }
}
