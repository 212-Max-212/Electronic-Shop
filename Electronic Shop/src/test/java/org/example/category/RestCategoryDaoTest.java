package org.example.category;

import org.example.rest.RestClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RestCategoryDaoTest {

    @Mock
    private RestClient restClient;

    private RestCategoryDao categoryDao;

    @BeforeEach
    void setUp() {
        categoryDao = new RestCategoryDao(restClient);
    }

    @Test
    void createShouldSendPostRequest() {
        Category category = new Category(null, "Phones", null);
        Category created = new Category(1L, "Phones", null);

        when(restClient.post("/categories", category, Category.class)).thenReturn(created);

        assertEquals(created, categoryDao.create(category));
        verify(restClient).post("/categories", category, Category.class);
    }

    @Test
    void findByIdShouldSendGetRequest() {
        Category expected = new Category(1L, "Phones", null);
        when(restClient.get("/categories/1", Category.class)).thenReturn(expected);

        assertEquals(expected, categoryDao.findById(1L));
        verify(restClient).get("/categories/1", Category.class);
    }

    @Test
    void findByNameShouldEncodeName() {
        Category expected = new Category(1L, "Home Electronics", null);
        when(restClient.get("/categories/by-name?name=Home+Electronics", Category.class)).thenReturn(expected);

        assertEquals(expected, categoryDao.findByName("Home Electronics"));
        verify(restClient).get("/categories/by-name?name=Home+Electronics", Category.class);
    }

    @Test
    void findByNameShouldEncodeSpecialCharacters() {
        Category expected = new Category(1L, "Phones & Tablets", null);

        when(restClient.get("/categories/by-name?name=Phones+%26+Tablets", Category.class)).thenReturn(expected);
        assertEquals(expected, categoryDao.findByName("Phones & Tablets"));
    }

    @Test
    void findParentCategoryShouldSendGetRequest() {
        Category child = new Category(2L, "Smartphones", 1L);
        Category parent = new Category(1L, "Phones", null);

        when(restClient.get("/categories/2/parent", Category.class)).thenReturn(parent);

        assertEquals(parent, categoryDao.findParentCategory(child));
        verify(restClient).get("/categories/2/parent", Category.class);
    }

    @Test
    void findParentCategoryShouldRejectNullCategory() {
        assertThrows(IllegalArgumentException.class, () -> categoryDao.findParentCategory(null));
        verifyNoInteractions(restClient);
    }

    @Test
    void findParentCategoryShouldRejectCategoryWithoutId() {
        Category category = new Category(null, "Phones", null);

        assertThrows(IllegalArgumentException.class, () -> categoryDao.findParentCategory(category));
        verifyNoInteractions(restClient);
    }

    @Test
    void findAllShouldReturnAllCategories() {
        List<Category> expected = List.of(
                new Category(1L, "Phones", null), new Category(2L, "Laptops", null)
        );

        when(restClient.getList("/categories", Category.class)).thenReturn(expected);

        assertEquals(expected, categoryDao.findAll());
        verify(restClient).getList("/categories", Category.class);
    }

    @Test
    void findAllShouldReturnEmptyList() {
        when(restClient.getList("/categories", Category.class)).thenReturn(List.of());
        assertTrue(categoryDao.findAll().isEmpty());
    }

    @Test
    void findByParentIdShouldReturnChildren() {
        List<Category> expected = List.of(
                new Category(2L, "Smartphones", 1L), new Category(3L, "Feature Phones", 1L)
        );

        when(restClient.getList("/categories/by-parent?parentId=1", Category.class)).thenReturn(expected);

        assertEquals(expected, categoryDao.findByParentId(1L));
        verify(restClient).getList("/categories/by-parent?parentId=1", Category.class);
    }

    @Test
    void findByParentIdShouldReturnRootCategoriesWhenNull() {
        List<Category> expected = List.of(new Category(1L, "Phones", null));
        when(restClient.getList("/categories/roots", Category.class)).thenReturn(expected);

        assertEquals(expected, categoryDao.findByParentId(null));
        verify(restClient).getList("/categories/roots", Category.class);
    }

    @Test
    void findRootCategoriesShouldReturnRootCategories() {
        List<Category> expected = List.of(
                new Category(1L, "Phones", null), new Category(2L, "Laptops", null)
        );

        when(restClient.getList("/categories/roots", Category.class)).thenReturn(expected);

        assertEquals(expected, categoryDao.findRootCategories());
        verify(restClient).getList("/categories/roots", Category.class);
    }

    @Test
    void updateShouldSendPutRequest() {
        Category category = new Category(1L, "Mobile Phones", null);

        categoryDao.update(category);
        verify(restClient).put("/categories/1", category);
    }

    @Test
    void deleteShouldSendDeleteRequest() {
        categoryDao.delete(1L);
        verify(restClient).delete("/categories/1");
    }
}
