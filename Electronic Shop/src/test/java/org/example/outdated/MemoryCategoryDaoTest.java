package org.example.category;

import org.example.outdated.MemoryCategoryDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class MemoryCategoryDaoTest {

    private MemoryCategoryDao dao;

    @BeforeEach
    void setUp() {
        dao = new MemoryCategoryDao();
    }

    private Category createCategory(String name, Long parentId) {
        return new Category(null, name, parentId);
    }

    private Category addCategory(String name, Long parentId) {
        return dao.create(createCategory(name, parentId));
    }

    // create

    @Test
    void createAssignsId() {
        Category created = addCategory("Electronics", null);
        assertEquals(1L, created.id());
    }

    @Test
    void createIncrementsId() {
        Category first = addCategory("Electronics", null);
        Category second = addCategory("Phones", first.id());

        assertEquals(1L, first.id());
        assertEquals(2L, second.id());
    }

    @Test
    void createRejectsCategoryWithExistingId() {
        Category category = createCategory("Electronics", null).withId(10L);
        assertThrows(IllegalArgumentException.class, () -> dao.create(category));
    }

    // findById

    @Test
    void findByIdReturnsCategory() {
        Category created = addCategory("Electronics", null);
        assertEquals(created, dao.findById(created.id()));
    }

    @Test
    void findByIdThrowsWhenCategoryDoesNotExist() {
        assertThrows(NoSuchElementException.class, () -> dao.findById(100L));
    }

    @Test
    void findByIdThrowsWhenIdIsNull() {
        assertThrows(NoSuchElementException.class, () -> dao.findById(null));
    }

    // findByName

    @Test
    void findByNameReturnsCategory() {
        Category created = addCategory("Electronics", null);
        assertEquals(created, dao.findByName("Electronics"));
    }

    @Test
    void findByNameThrowsWhenCategoryDoesNotExist() {
        assertThrows(NoSuchElementException.class, () -> dao.findByName("Unknown"));
    }

    // findParentCategory

    @Test
    void findParentCategoryReturnsParent() {
        Category parent = addCategory("Electronics", null);
        Category child = addCategory("Phones", parent.id());

        assertEquals(parent, dao.findParentCategory(child));
    }

    @Test
    void findParentCategoryThrowExceptionWhenCategoryHasNoParent() {
        Category root = addCategory("Electronics", null);
        assertThrows(NoSuchElementException.class, () -> dao.findParentCategory(root));
    }

    // findByParentId

    @Test
    void findByParentIdReturnsChildCategories() {
        Category parent = addCategory("Electronics", null);

        addCategory("Phones", parent.id());
        addCategory("Laptops", parent.id());
        addCategory("Clothing", null);

        assertEquals(2, dao.findByParentId(parent.id()).size());
    }

    @Test
    void findByParentIdReturnsEmptyListWhenThereAreNoChildren() {
        Category parent = addCategory("Electronics", null);
        assertTrue(dao.findByParentId(parent.id()).isEmpty());
    }

    // findRootCategories

    @Test
    void findRootCategoriesReturnsCategoriesWithoutParent() {
        Category root = addCategory("Electronics", null);

        addCategory("Phones", root.id());
        addCategory("Clothing", null);

        assertEquals(2, dao.findRootCategories().size());
    }

    @Test
    void findRootCategoriesReturnsEmptyListWhenThereAreNoRootCategories() {
        Category parent = addCategory("Electronics", null);
        addCategory("Phones", parent.id());

        // There is still one root category: Electronics.
        assertEquals(1, dao.findRootCategories().size());
    }

    // findAll

    @Test
    void findAllReturnsAllCategories() {
        addCategory("Electronics", null);
        addCategory("Clothing", null);

        assertEquals(2, dao.findAll().size());
    }

    @Test
    void findAllReturnsEmptyListWhenThereAreNoCategories() {
        assertTrue(dao.findAll().isEmpty());
    }

    @Test
    void findAllReturnsUnmodifiableList() {
        addCategory("Electronics", null);
        assertThrows(UnsupportedOperationException.class, () -> dao.findAll().clear());
    }

    // update

    @Test
    void updateReplacesCategory() {
        Category created = addCategory("Electronics", null);
        Category updated = created.withName("Consumer Electronics");

        dao.update(updated);
        assertEquals(updated, dao.findById(created.id()));
    }

    @Test
    void updateThrowsWhenCategoryDoesNotExist() {
        Category category = createCategory("Electronics", null).withId(100L);
        assertThrows(NoSuchElementException.class, () -> dao.update(category));
    }

    @Test
    void updateThrowsWhenIdIsNull() {
        Category category = createCategory("Electronics", null);
        assertThrows(NoSuchElementException.class, () -> dao.update(category));
    }

    // delete

    @Test
    void deleteRemovesCategory() {
        Category created = addCategory("Electronics", null);

        dao.delete(created.id());
        assertThrows(NoSuchElementException.class, () -> dao.findById(created.id()));
    }

    @Test
    void deleteThrowsWhenCategoryHasChildren() {
        Category parent = addCategory("Electronics", null);
        addCategory("Phones", parent.id());

        assertThrows(IllegalStateException.class, () -> dao.delete(parent.id()));
    }

    @Test
    void deleteThrowsWhenCategoryDoesNotExist() {
        assertThrows(NoSuchElementException.class, () -> dao.delete(100L));
    }

    @Test
    void deleteThrowsWhenIdIsNull() {
        assertThrows(NoSuchElementException.class, () -> dao.delete(null));
    }
}
