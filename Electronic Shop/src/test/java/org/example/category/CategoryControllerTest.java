package org.example.category;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.NoSuchElementException;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class CategoryControllerTest {

    @Mock
    private CategoryDao categoryDao;

    @InjectMocks
    private CategoryController categoryController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(categoryController)
                .build();

        objectMapper = new ObjectMapper();
    }

    @Test
    void findAllShouldReturnCategories() throws Exception {
        List<Category> categories = List.of(
                new Category(1L, "Phones", null), new Category(2L, "Smartphones", 1L)
        );

        when(categoryDao.findAll()).thenReturn(categories);

        mockMvc.perform(get("/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Phones"))
                .andExpect(jsonPath("$[1].name").value("Smartphones"))
                .andExpect(jsonPath("$[1].parentId").value(1));

        verify(categoryDao).findAll();
    }

    @Test
    void findByIdShouldReturnCategory() throws Exception {
        Category category = new Category(1L, "Phones", null);
        when(categoryDao.findById(1L)).thenReturn(category);

        mockMvc.perform(get("/categories/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Phones"))
                .andExpect(jsonPath("$.parentId").doesNotExist());

        verify(categoryDao).findById(1L);
    }

    @Test
    void findByIdShouldReturnNotFound() throws Exception {
        when(categoryDao.findById(999L)).thenThrow(new NoSuchElementException("Category not found"));
        mockMvc.perform(get("/categories/999")).andExpect(status().isNotFound());
    }

    @Test
    void findByNameShouldReturnCategory() throws Exception {
        Category category = new Category(1L, "Phones", null);
        when(categoryDao.findByName("Phones")).thenReturn(category);

        mockMvc.perform(get("/categories/by-name")
                        .param("name", "Phones"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Phones"));

        verify(categoryDao).findByName("Phones");
    }

    @Test
    void findByNameShouldReturnNotFound() throws Exception {
        when(categoryDao.findByName("Unknown")).thenThrow(new NoSuchElementException("Category not found"));

        mockMvc.perform(get("/categories/by-name")
                        .param("name", "Unknown"))
                .andExpect(status().isNotFound());
    }

    @Test
    void findParentCategoryShouldReturnParent() throws Exception {
        Category child = new Category(2L, "Smartphones", 1L);
        Category parent = new Category(1L, "Phones", null);

        when(categoryDao.findById(2L)).thenReturn(child);
        when(categoryDao.findParentCategory(child)).thenReturn(parent);

        mockMvc.perform(get("/categories/2/parent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Phones"));

        verify(categoryDao).findById(2L);
        verify(categoryDao).findParentCategory(child);
    }

    @Test
    void findParentCategoryShouldReturnNotFound() throws Exception {
        when(categoryDao.findById(1L)).thenThrow(new NoSuchElementException("Category not found"));
        mockMvc.perform(get("/categories/1/parent")).andExpect(status().isNotFound());
    }

    @Test
    void findRootCategoriesShouldReturnCategories() throws Exception {
        List<Category> categories = List.of(
                new Category(1L, "Phones", null), new Category(2L, "Laptops", null)
        );

        when(categoryDao.findRootCategories()).thenReturn(categories);

        mockMvc.perform(get("/categories/roots"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        verify(categoryDao).findRootCategories();
    }

    @Test
    void findByParentIdShouldReturnChildren() throws Exception {
        List<Category> categories = List.of(
                new Category(2L, "Smartphones", 1L), new Category(3L, "Feature Phones", 1L)
        );

        when(categoryDao.findByParentId(1L)).thenReturn(categories);

        mockMvc.perform(get("/categories/by-parent")
                        .param("parentId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        verify(categoryDao).findByParentId(1L);
    }

    @Test
    void findByParentIdShouldReturnRootCategoriesWhenParameterIsMissing() throws Exception {
        List<Category> categories = List.of(new Category(1L, "Phones", null));
        when(categoryDao.findByParentId(null)).thenReturn(categories);

        mockMvc.perform(get("/categories/by-parent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        verify(categoryDao).findByParentId(null);
    }

    @Test
    void createShouldReturnCreatedCategory() throws Exception {
        Category request = new Category(null, "Phones", null);
        Category created = new Category(1L, "Phones", null);

        when(categoryDao.create(request)).thenReturn(created);

        mockMvc.perform(post("/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Phones"));

        verify(categoryDao).create(request);
    }

    @Test
    void createShouldReturnBadRequest() throws Exception {
        Category request = new Category(1L, "Phones", null);
        when(categoryDao.create(request)).thenThrow(new IllegalArgumentException("Invalid category"));

        mockMvc.perform(post("/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateShouldReturnNoContent() throws Exception {
        Category request = new Category(999L, "Mobile Phones", 5L);

        mockMvc.perform(put("/categories/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNoContent());

        verify(categoryDao).update(new Category(1L, "Mobile Phones", 5L));
    }

    @Test
    void updateShouldReturnBadRequest() throws Exception {
        Category request = new Category(null, "Phones", null);

        doThrow(new IllegalArgumentException("Invalid category"))
                .when(categoryDao)
                .update(new Category(1L, "Phones", null));

        mockMvc.perform(put("/categories/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateShouldReturnNotFound() throws Exception {
        Category request = new Category(null, "Phones", null);

        doThrow(new NoSuchElementException("Category not found"))
                .when(categoryDao)
                .update(new Category(999L, "Phones", null));

        mockMvc.perform(put("/categories/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteShouldReturnNoContent() throws Exception {
        mockMvc.perform(delete("/categories/1")).andExpect(status().isNoContent());

        verify(categoryDao).delete(1L);
    }

    @Test
    void deleteShouldReturnNotFound() throws Exception {
        doThrow(new NoSuchElementException("Category not found")).when(categoryDao).delete(999L);

        mockMvc.perform(delete("/categories/999")).andExpect(status().isNotFound());
    }

    @Test
    void deleteShouldReturnConflictWhenCategoryHasChildren() throws Exception {
        doThrow(new IllegalStateException("Cannot delete category with subcategories")).when(categoryDao).delete(1L);

        mockMvc.perform(delete("/categories/1")).andExpect(status().isConflict());
    }
}
