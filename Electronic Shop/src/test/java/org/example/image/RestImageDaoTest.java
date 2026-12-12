package org.example.image;

import org.example.rest.RestClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RestImageDaoTest {

    @Mock
    private RestClient restClient;

    private RestImageDao imageDao;

    @BeforeEach
    void setUp() {
        imageDao = new RestImageDao(restClient);
    }

    @Test
    void findByProductIdShouldReturnImages() {
        List<Image> expected = List.of(
                new Image(1L, "first.png", 0), new Image(1L, "second.png", 1)
        );

        when(restClient.getList("/products/1/images", Image.class)).thenReturn(expected);

        assertEquals(expected, imageDao.findByProductId(1L));
        verify(restClient).getList("/products/1/images", Image.class);
    }

    @Test
    void findByProductIdShouldReturnEmptyList() {
        when(restClient.getList("/products/1/images", Image.class)).thenReturn(List.of());
        assertTrue(imageDao.findByProductId(1L).isEmpty());
    }

    @Test
    void findByProductIdShouldRejectNullId() {
        assertThrows(IllegalArgumentException.class, () -> imageDao.findByProductId(null));
        verifyNoInteractions(restClient);
    }

    @Test
    void findMainByProductIdShouldReturnImage() {
        Image expected = new Image(1L, "main.png", 0);
        when(restClient.get("/products/1/images/main", Image.class)).thenReturn(expected);

        assertEquals(Optional.of(expected), imageDao.findMainByProductId(1L));
        verify(restClient).get("/products/1/images/main", Image.class);
    }

    @Test
    void findMainByProductIdShouldReturnEmptyWhenResultIsNull() {
        when(restClient.get("/products/1/images/main", Image.class)).thenReturn(null);
        assertTrue(imageDao.findMainByProductId(1L).isEmpty());
    }

    @Test
    void findMainByProductIdShouldReturnEmptyWhenImageDoesNotExist() {
        when(restClient.get("/products/1/images/main", Image.class)).thenThrow(new NoSuchElementException());
        assertTrue(imageDao.findMainByProductId(1L).isEmpty());
    }

    @Test
    void findMainByProductIdShouldRejectNullId() {
        assertThrows(IllegalArgumentException.class, () -> imageDao.findMainByProductId(null));
        verifyNoInteractions(restClient);
    }

    @Test
    void saveShouldSendPutRequest() {
        Image image = new Image(1L, "phone.png", 0);

        imageDao.save(image);
        verify(restClient).put("/products/1/images/0", image);
    }

    @Test
    void saveShouldRejectNullImage() {
        assertThrows(IllegalArgumentException.class, () -> imageDao.save(null));
        verifyNoInteractions(restClient);
    }

    @Test
    void saveShouldRejectImageWithNullProductId() {
        Image image = new Image(null, "phone.png", 0);

        assertThrows(IllegalArgumentException.class, () -> imageDao.save(image));
        verifyNoInteractions(restClient);
    }

    @Test
    void deleteShouldSendDeleteRequest() {
        imageDao.delete(1L, 2);
        verify(restClient).delete("/products/1/images/2");
    }

    @Test
    void deleteShouldRejectNullProductId() {
        assertThrows(IllegalArgumentException.class, () -> imageDao.delete(null, 0));
        verifyNoInteractions(restClient);
    }
}
