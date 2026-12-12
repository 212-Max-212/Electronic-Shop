package org.example.image;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ImageControllerTest {

    @TempDir
    Path imageDirectory;

    @Mock
    private ImageDao imageDao;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        ImageController imageController = new ImageController(imageDao, imageDirectory.toString());

        mockMvc = MockMvcBuilders
                .standaloneSetup(imageController)
                .build();

        objectMapper = new ObjectMapper();
    }

    @Test
    void findByProductIdShouldReturnImages() throws Exception {
        List<Image> images = List.of(
                new Image(1L, "first.png", 0), new Image(1L, "second.png", 1)
        );

        when(imageDao.findByProductId(1L)).thenReturn(images);

        mockMvc.perform(get("/products/1/images"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].path").value("first.png"))
                .andExpect(jsonPath("$[1].path").value("second.png"));

        verify(imageDao).findByProductId(1L);
    }

    @Test
    void findMainByProductIdShouldReturnMainImage() throws Exception {
        Image image = new Image(1L, "main.png", 0);
        when(imageDao.findMainByProductId(1L)).thenReturn(Optional.of(image));

        mockMvc.perform(get("/products/1/images/main"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.path").value("main.png"))
                .andExpect(jsonPath("$.sortOrder").value(0));
    }

    @Test
    void findMainByProductIdShouldReturnNotFound() throws Exception {
        when(imageDao.findMainByProductId(1L)).thenReturn(Optional.empty());
        mockMvc.perform(get("/products/1/images/main")).andExpect(status().isNotFound());
    }

    @Test
    void saveShouldReturnNoContent() throws Exception {
        Image image = new Image(1L, "phone.png", 0);

        mockMvc.perform(put("/products/1/images/0")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(image)))
                .andExpect(status().isNoContent());

        verify(imageDao).save(image);
    }

    @Test
    void saveShouldReturnBadRequestWhenProductIdDoesNotMatch() throws Exception {
        Image image = new Image(2L, "phone.png", 0);

        mockMvc.perform(put("/products/1/images/0")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(image)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(imageDao);
    }

    @Test
    void saveShouldReturnBadRequestWhenSortOrderDoesNotMatch() throws Exception {
        Image image = new Image(1L, "phone.png", 1);

        mockMvc.perform(put("/products/1/images/0")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(image)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(imageDao);
    }

    @Test
    void saveShouldReturnBadRequestWhenDaoRejectsImage() throws Exception {
        Image image = new Image(1L, "phone.png", 0);
        doThrow(new IllegalArgumentException("Invalid image")).when(imageDao).save(image);

        mockMvc.perform(put("/products/1/images/0")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(image)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deleteShouldReturnNoContent() throws Exception {
        mockMvc.perform(delete("/products/1/images/0")).andExpect(status().isNoContent());
        verify(imageDao).delete(1L, 0);
    }

    @Test
    void deleteShouldReturnNotFound() throws Exception {
        doThrow(new NoSuchElementException("Image not found")).when(imageDao).delete(1L, 0);
        mockMvc.perform(delete("/products/1/images/0")).andExpect(status().isNotFound());
    }

    @Test
    void getImageShouldReturnFile() throws Exception {
        byte[] content = {1, 2, 3, 4};
        Files.write(imageDirectory.resolve("phone.png"), content);

        when(imageDao.findByProductId(1L))
                .thenReturn(List.of(new Image(1L, "phone.png", 0)));

        mockMvc.perform(get("/products/1/images/0/file"))
                .andExpect(status().isOk())
                .andExpect(content().bytes(content));
    }

    @Test
    void getImageShouldReturnNotFoundWhenImageDoesNotExist() throws Exception {
        when(imageDao.findByProductId(1L)).thenReturn(List.of());
        mockMvc.perform(get("/products/1/images/0/file")).andExpect(status().isNotFound());
    }

    @Test
    void getImageShouldReturnNotFoundWhenPathIsMissing() throws Exception {
        when(imageDao.findByProductId(1L)).thenReturn(List.of(new Image(1L, " ", 0)));
        mockMvc.perform(get("/products/1/images/0/file")).andExpect(status().isNotFound());
    }

    @Test
    void getImageShouldReturnNotFoundWhenFileDoesNotExist() throws Exception {
        when(imageDao.findByProductId(1L)).thenReturn(List.of(new Image(1L, "missing.png", 0)));
        mockMvc.perform(get("/products/1/images/0/file")).andExpect(status().isNotFound());
    }

    @Test
    void getImageShouldRejectPathOutsideImageDirectory() throws Exception {
        when(imageDao.findByProductId(1L)).thenReturn(List.of(new Image(1L, "../outside-image-test.png", 0)));
        mockMvc.perform(get("/products/1/images/0/file")).andExpect(status().isForbidden());
    }
}
