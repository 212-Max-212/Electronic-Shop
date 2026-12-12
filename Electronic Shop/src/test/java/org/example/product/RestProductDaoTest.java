package org.example.product;

import org.example.rest.RestClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RestProductDaoTest {

    private RestClient restClient;
    private RestProductDao dao;

    private Product product;

    @BeforeEach
    void setUp() {
        restClient = mock(RestClient.class);
        dao = new RestProductDao(restClient);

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
    void createShouldSendPostRequest() {
        when(restClient.post("/products", product, Product.class)).thenReturn(product);
        Product result = dao.create(product);

        assertEquals(product, result);
        verify(restClient).post("/products", product, Product.class);
    }

    @Test
    void createShouldRejectNullProduct() {
        assertThrows(IllegalArgumentException.class, () -> dao.create(null));
        verifyNoInteractions(restClient);
    }

    @Test
    void findByIdShouldSendGetRequest() {
        when(restClient.get("/products/1", Product.class)).thenReturn(product);
        Product result = dao.findById(1L);

        assertEquals(product, result);
        verify(restClient).get("/products/1", Product.class);
    }

    @Test
    void findByIdShouldRejectNullId() {
        assertThrows(IllegalArgumentException.class, () -> dao.findById(null));
        verifyNoInteractions(restClient);
    }

    @Test
    void findByNameShouldSendEncodedGetRequest() {
        when(restClient.get("/products/by-name?name=Phone+X", Product.class)).thenReturn(product);
        Product result = dao.findByName(" Phone X ");

        assertEquals(product, result);
        verify(restClient).get("/products/by-name?name=Phone+X", Product.class);
    }

    @Test
    void findByNameShouldEncodeSpecialCharacters() {
        when(restClient.get("/products/by-name?name=Phone%26Tablet", Product.class)).thenReturn(product);
        Product result = dao.findByName("Phone&Tablet");

        assertEquals(product, result);
        verify(restClient).get("/products/by-name?name=Phone%26Tablet", Product.class);
    }

    @Test
    void findByNameShouldRejectNullName() {
        assertThrows(IllegalArgumentException.class, () -> dao.findByName(null));
        verifyNoInteractions(restClient);
    }

    @Test
    void findByNameShouldRejectBlankName() {
        assertThrows(IllegalArgumentException.class, () -> dao.findByName("   "));
        verifyNoInteractions(restClient);
    }

    @Test
    void findByCategoryShouldSendGetRequest() {
        List<Product> products = List.of(product);

        when(restClient.getList("/products/category/2", Product.class)).thenReturn(products);
        List<Product> result = dao.findByCategory(2L);

        assertEquals(products, result);
        verify(restClient).getList("/products/category/2", Product.class);
    }

    @Test
    void findByCategoryShouldRejectNullId() {
        assertThrows(IllegalArgumentException.class, () -> dao.findByCategory(null));
        verifyNoInteractions(restClient);
    }

    @Test
    void findByBrandShouldSendGetRequest() {
        List<Product> products = List.of(product);

        when(restClient.getList("/products/brand/1", Product.class)).thenReturn(products);
        List<Product> result = dao.findByBrand(1L);

        assertEquals(products, result);
        verify(restClient).getList("/products/brand/1", Product.class);
    }

    @Test
    void findByBrandShouldRejectNullId() {
        assertThrows(IllegalArgumentException.class, () -> dao.findByBrand(null));
        verifyNoInteractions(restClient);
    }

    @Test
    void findAllAvailableShouldSendGetRequest() {
        List<Product> products = List.of(product);

        when(restClient.getList("/products/available", Product.class)).thenReturn(products);
        List<Product> result = dao.findAllAvailable();

        assertEquals(products, result);
        verify(restClient).getList("/products/available", Product.class);
    }

    @Test
    void findInPriceRangeShouldSendGetRequest() {
        BigDecimal lower = new BigDecimal("100.00");
        BigDecimal upper = new BigDecimal("500.00");

        when(restClient.getList("/products/price-range?lowerPrice=100.00&upperPrice=500.00", Product.class))
                .thenReturn(List.of(product));

        List<Product> result = dao.findInPriceRange(lower, upper);

        assertEquals(1, result.size());
        verify(restClient).getList("/products/price-range?lowerPrice=100.00&upperPrice=500.00", Product.class);
    }

    @Test
    void findInPriceRangeShouldRejectNullLowerPrice() {
        assertThrows(
                IllegalArgumentException.class,
                () -> dao.findInPriceRange(null, new BigDecimal("100.00"))
        );

        verifyNoInteractions(restClient);
    }

    @Test
    void findInPriceRangeShouldRejectNullUpperPrice() {
        assertThrows(
                IllegalArgumentException.class,
                () -> dao.findInPriceRange(new BigDecimal("100.00"), null)
        );

        verifyNoInteractions(restClient);
    }

    @Test
    void findInPriceRangeShouldRejectNegativeLowerPrice() {
        assertThrows(
                IllegalArgumentException.class,
                () -> dao.findInPriceRange(new BigDecimal("-1.00"), new BigDecimal("100.00"))
        );

        verifyNoInteractions(restClient);
    }

    @Test
    void findInPriceRangeShouldRejectNegativeUpperPrice() {
        assertThrows(
                IllegalArgumentException.class, () -> dao.findInPriceRange(BigDecimal.ZERO, new BigDecimal("-1.00"))
        );

        verifyNoInteractions(restClient);
    }

    @Test
    void findInPriceRangeShouldRejectInvalidRange() {
        assertThrows(
                IllegalArgumentException.class,
                () -> dao.findInPriceRange(new BigDecimal("200.00"), new BigDecimal("100.00"))
        );

        verifyNoInteractions(restClient);
    }

    @Test
    void findAllShouldSendPaginationParameters() {
        when(restClient.getList("/products?limit=24&offset=10", Product.class)).thenReturn(List.of(product));
        List<Product> result = dao.findAll(24, 10);

        assertEquals(1, result.size());
        verify(restClient).getList("/products?limit=24&offset=10", Product.class);
    }

    @Test
    void countAllShouldSendGetRequest() {
        when(restClient.get("/products/count", Long.class)).thenReturn(5L);
        long result = dao.countAll();

        assertEquals(5L, result);
        verify(restClient).get("/products/count", Long.class);
    }

    @Test
    void updateShouldSendPutRequest() {
        dao.update(product);
        verify(restClient).put("/products/1", product);
    }

    @Test
    void updateShouldRejectNullProduct() {
        assertThrows(IllegalArgumentException.class, () -> dao.update(null));
        verifyNoInteractions(restClient);
    }

    @Test
    void updateShouldRejectProductWithoutId() {
        Product withoutId = product.withId(null);

        assertThrows(IllegalArgumentException.class, () -> dao.update(withoutId));
        verifyNoInteractions(restClient);
    }

    @Test
    void deactivateShouldSendPatchRequest() {
        dao.deactivate(1L);
        verify(restClient).patch("/products/1/deactivate", null);
    }

    @Test
    void deactivateShouldRejectNullId() {
        assertThrows(IllegalArgumentException.class, () -> dao.deactivate(null));
        verifyNoInteractions(restClient);
    }

    @Test
    void reactivateShouldSendPatchRequest() {
        dao.reactivate(1L);
        verify(restClient).patch("/products/1/reactivate", null);
    }

    @Test
    void reactivateShouldRejectNullId() {
        assertThrows(IllegalArgumentException.class, () -> dao.reactivate(null));
        verifyNoInteractions(restClient);
    }
}
