package org.example.product;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ProductControllerTest {

    private ProductDao productDao;
    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    private Product product;

    @BeforeEach
    void setUp() {
        productDao = mock(ProductDao.class);

        objectMapper = new ObjectMapper().findAndRegisterModules();

        mockMvc = MockMvcBuilders
                .standaloneSetup(new ProductController(productDao))
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();

        product = new Product(
                1L,
                "Phone",
                "Model X",
                "Test description",
                new BigDecimal("499.99"),
                10,
                "{\"color\":\"black\"}",
                1L,
                2L,
                true,
                Instant.parse("2026-01-01T10:00:00Z")
        );
    }

    @Test
    void createShouldReturnCreatedProduct() throws Exception {
        when(productDao.create(any(Product.class))).thenReturn(product);

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(product)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.name", is("Phone")))
                .andExpect(jsonPath("$.model", is("Model X")))
                .andExpect(jsonPath("$.price", is(499.99)))
                .andExpect(jsonPath("$.stock", is(10)))
                .andExpect(jsonPath("$.active", is(true)));

        verify(productDao).create(any(Product.class));
    }

    @Test
    void createShouldReturnBadRequestWhenDaoRejectsProduct() throws Exception {
        when(productDao.create(any(Product.class))).thenThrow(new IllegalArgumentException("Invalid product"));

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(product)))
                .andExpect(status().isBadRequest());

        verify(productDao).create(any(Product.class));
    }

    @Test
    void findByIdShouldReturnProduct() throws Exception {
        when(productDao.findById(1L)).thenReturn(product);

        mockMvc.perform(get("/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.name", is("Phone")))
                .andExpect(jsonPath("$.price", is(499.99)));

        verify(productDao).findById(1L);
    }

    @Test
    void findByIdShouldReturnNotFoundWhenMissing() throws Exception {
        when(productDao.findById(999L)).thenThrow(new NoSuchElementException("Product not found"));

        mockMvc.perform(get("/products/999"))
                .andExpect(status().isNotFound());

        verify(productDao).findById(999L);
    }

    @Test
    void findByNameShouldReturnProduct() throws Exception {
        when(productDao.findByName("Phone")).thenReturn(product);

        mockMvc.perform(get("/products/by-name")
                        .param("name", "  Phone  "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Phone")));

        verify(productDao).findByName("Phone");
    }

    @Test
    void findByNameShouldReturnBadRequestWhenNameIsBlank() throws Exception {
        mockMvc.perform(get("/products/by-name")
                        .param("name", "   "))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productDao);
    }

    @Test
    void findByNameShouldReturnNotFoundWhenMissing() throws Exception {
        when(productDao.findByName("Unknown")).thenThrow(new NoSuchElementException("Product not found"));

        mockMvc.perform(get("/products/by-name")
                        .param("name", "Unknown"))
                .andExpect(status().isNotFound());

        verify(productDao).findByName("Unknown");
    }

    @Test
    void findByCategoryShouldReturnProducts() throws Exception {
        when(productDao.findByCategory(2L)).thenReturn(List.of(product));

        mockMvc.perform(get("/products/category/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name", is("Phone")));

        verify(productDao).findByCategory(2L);
    }

    @Test
    void findByCategoryShouldReturnEmptyList() throws Exception {
        when(productDao.findByCategory(2L)).thenReturn(List.of());

        mockMvc.perform(get("/products/category/2"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(productDao).findByCategory(2L);
    }

    @Test
    void findByBrandShouldReturnProducts() throws Exception {
        when(productDao.findByBrand(1L)).thenReturn(List.of(product));

        mockMvc.perform(get("/products/brand/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name", is("Phone")));

        verify(productDao).findByBrand(1L);
    }

    @Test
    void findAllAvailableShouldReturnProducts() throws Exception {
        when(productDao.findAllAvailable()).thenReturn(List.of(product));

        mockMvc.perform(get("/products/available"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        verify(productDao).findAllAvailable();
    }

    @Test
    void findInPriceRangeShouldReturnProducts() throws Exception {
        when(productDao.findInPriceRange(new BigDecimal("100.00"), new BigDecimal("500.00")))
                .thenReturn(List.of(product));

        mockMvc.perform(get("/products/price-range")
                        .param("lowerPrice", "100.00")
                        .param("upperPrice", "500.00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        verify(productDao).findInPriceRange(new BigDecimal("100.00"), new BigDecimal("500.00"));
    }

    @Test
    void findInPriceRangeShouldRejectNegativeLowerPrice() throws Exception {
        mockMvc.perform(get("/products/price-range")
                        .param("lowerPrice", "-1")
                        .param("upperPrice", "500"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productDao);
    }

    @Test
    void findInPriceRangeShouldRejectNegativeUpperPrice() throws Exception {
        mockMvc.perform(get("/products/price-range")
                        .param("lowerPrice", "0")
                        .param("upperPrice", "-1"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productDao);
    }

    @Test
    void findInPriceRangeShouldRejectLowerPriceGreaterThanUpperPrice() throws Exception {
        mockMvc.perform(get("/products/price-range")
                        .param("lowerPrice", "500")
                        .param("upperPrice", "100"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productDao);
    }

    @Test
    void findInPriceRangeShouldReturnBadRequestWhenDaoRejectsRange() throws Exception {
        when(productDao.findInPriceRange(new BigDecimal("100"), new BigDecimal("500")))
                .thenThrow(new IllegalArgumentException("Invalid range"));

        mockMvc.perform(get("/products/price-range")
                        .param("lowerPrice", "100")
                        .param("upperPrice", "500"))
                .andExpect(status().isBadRequest());

        verify(productDao).findInPriceRange(new BigDecimal("100"), new BigDecimal("500"));
    }

    @Test
    void findAllShouldUseDefaultPagination() throws Exception {
        when(productDao.findAll(24, 0)).thenReturn(List.of(product));

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        verify(productDao).findAll(24, 0);
    }

    @Test
    void findAllShouldUseProvidedPagination() throws Exception {
        when(productDao.findAll(10, 20)).thenReturn(List.of(product));

        mockMvc.perform(get("/products")
                        .param("limit", "10")
                        .param("offset", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        verify(productDao).findAll(10, 20);
    }

    @Test
    void findAllShouldReturnBadRequestWhenLimitIsInvalid() throws Exception {
        when(productDao.findAll(0, 0)).thenThrow(new IllegalArgumentException("Limit must be greater than 0"));

        mockMvc.perform(get("/products")
                        .param("limit", "0")
                        .param("offset", "0"))
                .andExpect(status().isBadRequest());

        verify(productDao).findAll(0, 0);
    }

    @Test
    void findAllShouldReturnBadRequestWhenOffsetIsNegative() throws Exception {
        when(productDao.findAll(10, -1)).thenThrow(new IllegalArgumentException("Offset cannot be negative"));

        mockMvc.perform(get("/products")
                        .param("limit", "10")
                        .param("offset", "-1"))
                .andExpect(status().isBadRequest());

        verify(productDao).findAll(10, -1);
    }

    @Test
    void countAllShouldReturnCount() throws Exception {
        when(productDao.countAll()).thenReturn(15L);

        mockMvc.perform(get("/products/count"))
                .andExpect(status().isOk())
                .andExpect(content().string("15"));

        verify(productDao).countAll();
    }

    @Test
    void updateShouldReturnNoContent() throws Exception {
        doNothing().when(productDao).update(any(Product.class));

        mockMvc.perform(put("/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(product)))
                .andExpect(status().isNoContent());

        verify(productDao).update(any(Product.class));
    }

    @Test
    void updateShouldRejectMismatchedId() throws Exception {
        Product mismatched = product.withId(2L);

        mockMvc.perform(put("/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mismatched)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productDao);
    }

    @Test
    void updateShouldReturnNotFoundWhenProductDoesNotExist() throws Exception {
        doThrow(new NoSuchElementException("Product not found")).when(productDao).update(any(Product.class));

        mockMvc.perform(put("/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(product)))
                .andExpect(status().isNotFound());

        verify(productDao).update(any(Product.class));
    }

    @Test
    void updateShouldReturnBadRequestWhenDaoRejectsProduct() throws Exception {
        doThrow(new IllegalArgumentException("Invalid product")).when(productDao).update(any(Product.class));

        mockMvc.perform(put("/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(product)))
                .andExpect(status().isBadRequest());

        verify(productDao).update(any(Product.class));
    }

    @Test
    void deactivateShouldReturnNoContent() throws Exception {
        doNothing().when(productDao).deactivate(1L);

        mockMvc.perform(patch("/products/1/deactivate")).andExpect(status().isNoContent());
        verify(productDao).deactivate(1L);
    }

    @Test
    void deactivateShouldReturnNotFoundWhenProductDoesNotExist() throws Exception {
        doThrow(new NoSuchElementException("Product not found"))
                .when(productDao).deactivate(999L);

        mockMvc.perform(patch("/products/999/deactivate")).andExpect(status().isNotFound());
        verify(productDao).deactivate(999L);
    }

    @Test
    void reactivateShouldReturnNoContent() throws Exception {
        doNothing().when(productDao).reactivate(1L);

        mockMvc.perform(patch("/products/1/reactivate")).andExpect(status().isNoContent());
        verify(productDao).reactivate(1L);
    }

    @Test
    void reactivateShouldReturnNotFoundWhenProductDoesNotExist() throws Exception {
        doThrow(new NoSuchElementException("Product not found")).when(productDao).reactivate(999L);

        mockMvc.perform(patch("/products/999/reactivate")).andExpect(status().isNotFound());
        verify(productDao).reactivate(999L);
    }
}
