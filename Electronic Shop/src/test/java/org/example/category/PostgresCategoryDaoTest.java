package org.example.category;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
class PostgresCategoryDaoTest {

    @Container
    static final PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16-alpine")
                    .withDatabaseName("test_db")
                    .withUsername("test")
                    .withPassword("test");

    private PostgresCategoryDao categoryDao;

    @BeforeEach
    void setUp() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setDriverClassName("org.postgresql.Driver");
        dataSource.setUrl(postgres.getJdbcUrl());
        dataSource.setUsername(postgres.getUsername());
        dataSource.setPassword(postgres.getPassword());

        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        categoryDao = new PostgresCategoryDao(jdbcTemplate);

        jdbcTemplate.execute("DROP TABLE IF EXISTS category CASCADE");

        jdbcTemplate.execute("""
                CREATE TABLE category (
                    id BIGSERIAL PRIMARY KEY,
                    name VARCHAR(50) NOT NULL UNIQUE,
                    parent_id BIGINT REFERENCES category(id),
                    CHECK (parent_id IS NULL OR parent_id <> id)
                )
                """);
    }

    private Category createCategory(String name) {
        return new Category(null, name, null);
    }

    @Test
    void createShouldSaveRootCategory() {
        Category created = categoryDao.create(createCategory("Phones"));

        assertNotNull(created.id());
        assertEquals("Phones", created.name());
        assertNull(created.parentId());
    }

    @Test
    void createShouldSaveChildCategory() {
        Category parent = categoryDao.create(createCategory("Phones"));
        Category created = categoryDao.create(new Category(null, "Smartphones", parent.id()));

        assertNotNull(created.id());
        assertEquals("Smartphones", created.name());
        assertEquals(parent.id(), created.parentId());
    }

    @Test
    void createShouldAllowZeroId() {
        Category created = categoryDao.create(new Category(0L, "Laptops", null));

        assertNotNull(created.id());
        assertEquals("Laptops", created.name());
    }

    @Test
    void createShouldRejectNullCategory() {
        assertThrows(IllegalArgumentException.class, () -> categoryDao.create(null));
    }

    @Test
    void createShouldRejectCategoryWithExistingId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> categoryDao.create(new Category(10L, "Phones", null))
        );
    }

    @Test
    void createShouldRejectDuplicateName() {
        categoryDao.create(createCategory("Phones"));
        assertThrows(DuplicateKeyException.class, () -> categoryDao.create(createCategory("Phones")));
    }

    @Test
    void findByIdShouldReturnCategory() {
        Category created = categoryDao.create(createCategory("Phones"));
        assertEquals(created, categoryDao.findById(created.id()));
    }

    @Test
    void findByIdShouldThrowWhenCategoryDoesNotExist() {
        assertThrows(NoSuchElementException.class, () -> categoryDao.findById(999L));
    }

    @Test
    void findByNameShouldReturnCategory() {
        Category created = categoryDao.create(createCategory("Phones"));
        assertEquals(created, categoryDao.findByName("Phones"));
    }

    @Test
    void findByNameShouldThrowWhenCategoryDoesNotExist() {
        assertThrows(NoSuchElementException.class, () -> categoryDao.findByName("Unknown"));
    }

    @Test
    void findParentCategoryShouldReturnParent() {
        Category parent = categoryDao.create(createCategory("Phones"));
        Category child = categoryDao.create(new Category(null, "Smartphones", parent.id()));

        assertEquals(parent, categoryDao.findParentCategory(child));
    }

    @Test
    void findParentCategoryShouldThrowWhenCategoryHasNoParent() {
        Category root = categoryDao.create(createCategory("Phones"));
        assertThrows(NoSuchElementException.class, () -> categoryDao.findParentCategory(root));
    }

    @Test
    void findParentCategoryShouldThrowWhenParentDoesNotExist() {
        Category category = new Category(1L, "Phones", 999L);
        assertThrows(NoSuchElementException.class, () -> categoryDao.findParentCategory(category));
    }

    @Test
    void findAllShouldReturnAllCategoriesOrderedById() {
        Category first = categoryDao.create(createCategory("Phones"));
        Category second = categoryDao.create(createCategory("Laptops"));
        Category third = categoryDao.create(createCategory("Accessories"));

        List<Category> result = categoryDao.findAll();

        assertEquals(List.of(first, second, third), result);
    }

    @Test
    void findAllShouldReturnEmptyList() {
        assertTrue(categoryDao.findAll().isEmpty());
    }

    @Test
    void findByParentIdShouldReturnChildCategories() {
        Category parent = categoryDao.create(createCategory("Phones"));

        Category first = categoryDao.create(new Category(null, "Smartphones", parent.id()));
        Category second = categoryDao.create(new Category(null, "Feature Phones", parent.id()));

        categoryDao.create(createCategory("Laptops"));
        assertEquals(List.of(first, second), categoryDao.findByParentId(parent.id()));
    }

    @Test
    void findByParentIdShouldReturnRootCategoriesWhenNull() {
        Category first = categoryDao.create(createCategory("Phones"));
        Category second = categoryDao.create(createCategory("Laptops"));

        categoryDao.create(new Category(null, "Smartphones", first.id()));
        assertEquals(List.of(first, second), categoryDao.findByParentId(null));
    }

    @Test
    void findByParentIdShouldReturnEmptyListWhenNoChildrenExist() {
        Category parent = categoryDao.create(createCategory("Phones"));
        assertTrue(categoryDao.findByParentId(parent.id()).isEmpty());
    }

    @Test
    void findRootCategoriesShouldReturnOnlyRootCategories() {
        Category first = categoryDao.create(createCategory("Phones"));
        Category second = categoryDao.create(createCategory("Laptops"));

        categoryDao.create(new Category(null, "Smartphones", first.id()));
        assertEquals(List.of(first, second), categoryDao.findRootCategories());
    }

    @Test
    void findRootCategoriesShouldReturnEmptyList() {
        assertTrue(categoryDao.findRootCategories().isEmpty());
    }

    @Test
    void updateShouldChangeCategoryName() {
        Category created = categoryDao.create(createCategory("Phones"));

        categoryDao.update(created.withName("Mobile Phones"));
        assertEquals("Mobile Phones", categoryDao.findById(created.id()).name());
    }

    @Test
    void updateShouldChangeParentId() {
        Category firstParent = categoryDao.create(createCategory("Electronics"));
        Category secondParent = categoryDao.create(createCategory("Accessories"));

        Category child = categoryDao.create(new Category(null, "Phones", firstParent.id()));

        categoryDao.update(child.withParentId(secondParent.id()));
        assertEquals(secondParent.id(), categoryDao.findById(child.id()).parentId());
    }

    @Test
    void updateShouldAllowRemovingParent() {
        Category parent = categoryDao.create(createCategory("Phones"));
        Category child = categoryDao.create(new Category(null, "Smartphones", parent.id()));

        categoryDao.update(child.withParentId(null));
        assertNull(categoryDao.findById(child.id()).parentId());
    }

    @Test
    void updateShouldRejectNullCategory() {
        assertThrows(IllegalArgumentException.class, () -> categoryDao.update(null));
    }

    @Test
    void updateShouldRejectCategoryWithoutId() {
        assertThrows(IllegalArgumentException.class, () -> categoryDao.update(createCategory("Phones")));
    }

    @Test
    void updateShouldRejectCategoryWithZeroId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> categoryDao.update(new Category(0L, "Phones", null))
        );
    }

    @Test
    void updateShouldRejectCategoryAsItsOwnParent() {
        Category category = categoryDao.create(createCategory("Phones"));

        assertThrows(
                IllegalArgumentException.class,
                () -> categoryDao.update(new Category(category.id(), "Phones", category.id()))
        );
    }

    @Test
    void updateShouldThrowWhenCategoryDoesNotExist() {
        assertThrows(
                NoSuchElementException.class,
                () -> categoryDao.update(new Category(999L, "Phones", null))
        );
    }

    @Test
    void deleteShouldRemoveCategory() {
        Category category = categoryDao.create(createCategory("Phones"));

        categoryDao.delete(category.id());
        assertThrows(NoSuchElementException.class, () -> categoryDao.findById(category.id()));
    }

    @Test
    void deleteShouldThrowWhenCategoryDoesNotExist() {
        assertThrows(NoSuchElementException.class, () -> categoryDao.delete(999L));
    }

    @Test
    void deleteShouldRejectCategoryWithChildren() {
        Category parent = categoryDao.create(createCategory("Phones"));
        categoryDao.create(new Category(null, "Smartphones", parent.id()));

        assertThrows(IllegalStateException.class, () -> categoryDao.delete(parent.id()));
        assertNotNull(categoryDao.findById(parent.id()));
    }

    @Test
    void deleteShouldAllowDeletingChildBeforeParent() {
        Category parent = categoryDao.create(createCategory("Phones"));
        Category child = categoryDao.create(new Category(null, "Smartphones", parent.id()));

        categoryDao.delete(child.id());
        categoryDao.delete(parent.id());

        assertTrue(categoryDao.findAll().isEmpty());
    }
}
