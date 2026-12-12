package org.example.brand;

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

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class BrandControllerTest {

    @Mock
    private BrandDao brandDao;

    @InjectMocks
    private BrandController brandController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(brandController)
                .build();

        objectMapper = new ObjectMapper();
    }

    @Test
    void findAllShouldReturnBrands() throws Exception {
        List<Brand> brands = List.of(new Brand(1L, "Samsung"), new Brand(2L, "Apple"));

        when(brandDao.findAll()).thenReturn(brands);

        mockMvc.perform(get("/brands"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Samsung"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].name").value("Apple"));

        verify(brandDao).findAll();
    }

    @Test
    void findAllShouldReturnEmptyList() throws Exception {
        when(brandDao.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/brands"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        verify(brandDao).findAll();
    }

    @Test
    void findByIdShouldReturnBrand() throws Exception {
        Brand brand = new Brand(1L, "Samsung");

        when(brandDao.findById(1L)).thenReturn(brand);

        mockMvc.perform(get("/brands/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Samsung"));

        verify(brandDao).findById(1L);
    }

    @Test
    void createShouldReturnCreatedBrand() throws Exception {
        Brand request = new Brand(null, "Samsung");
        Brand created = new Brand(1L, "Samsung");

        when(brandDao.create(request)).thenReturn(created);

        mockMvc.perform(post("/brands")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Samsung"));

        verify(brandDao).create(request);
    }

    @Test
    void updateShouldUseIdFromPath() throws Exception {
        Brand request = new Brand(999L, "Samsung Electronics");

        mockMvc.perform(put("/brands/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().string(""));

        verify(brandDao).update(new Brand(1L, "Samsung Electronics"));
    }

    @Test
    void deleteShouldReturnSuccess() throws Exception {
        mockMvc.perform(delete("/brands/1"))
                .andExpect(status().isOk())
                .andExpect(content().string(""));

        verify(brandDao).delete(1L);
    }
}
