package org.example.image;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
class PostgresImageDaoTest {

    @Container
    static final PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16-alpine")
                    .withDatabaseName("test_db")
                    .withUsername("test")
                    .withPassword("test");

    private PostgresImageDao imageDao;

    @BeforeEach
    void setUp() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setDriverClassName("org.postgresql.Driver");
        dataSource.setUrl(postgres.getJdbcUrl());
        dataSource.setUsername(postgres.getUsername());
        dataSource.setPassword(postgres.getPassword());

        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        imageDao = new PostgresImageDao(jdbcTemplate);

        jdbcTemplate.execute("DROP TABLE IF EXISTS product_image");

        jdbcTemplate.execute("""
                CREATE TABLE product_image (
                    product_id BIGINT NOT NULL,
                    path VARCHAR(500) NOT NULL,
                    sort_order INTEGER NOT NULL,
                    PRIMARY KEY (product_id, sort_order)
                )
                """);
    }

    @Test
    void findByProductIdShouldReturnImagesOrderedBySortOrder() {
        imageDao.save(new Image(1L, "third.png", 2));
        imageDao.save(new Image(1L, "first.png", 0));
        imageDao.save(new Image(1L, "second.png", 1));
        imageDao.save(new Image(2L, "other.png", 0));

        assertEquals(
                List.of(
                        new Image(1L, "first.png", 0),
                        new Image(1L, "second.png", 1),
                        new Image(1L, "third.png", 2)
                ),
                imageDao.findByProductId(1L)
        );
    }

    @Test
    void findByProductIdShouldReturnEmptyList() {
        assertTrue(imageDao.findByProductId(999L).isEmpty());
    }

    @Test
    void findMainByProductIdShouldReturnMainImage() {
        imageDao.save(new Image(1L, "second.png", 1));
        imageDao.save(new Image(1L, "main.png", 0));

        assertEquals(Optional.of(new Image(1L, "main.png", 0)), imageDao.findMainByProductId(1L));
    }

    @Test
    void findMainByProductIdShouldReturnEmptyWhenMainImageDoesNotExist() {
        imageDao.save(new Image(1L, "second.png", 1));
        assertTrue(imageDao.findMainByProductId(1L).isEmpty());
    }

    @Test
    void saveShouldInsertImage() {
        Image image = new Image(1L, "phone.png", 0);

        imageDao.save(image);
        assertEquals(List.of(image), imageDao.findByProductId(1L));
    }

    @Test
    void saveShouldUpdateExistingImage() {
        imageDao.save(new Image(1L, "old.png", 0));
        imageDao.save(new Image(1L, "new.png", 0));

        assertEquals(List.of(new Image(1L, "new.png", 0)), imageDao.findByProductId(1L));
    }

    @Test
    void saveShouldAllowSameSortOrderForDifferentProducts() {
        Image first = new Image(1L, "first.png", 0);
        Image second = new Image(2L, "second.png", 0);

        imageDao.save(first);
        imageDao.save(second);

        assertEquals(List.of(first), imageDao.findByProductId(1L));
        assertEquals(List.of(second), imageDao.findByProductId(2L));
    }

    @Test
    void deleteShouldRemoveImage() {
        imageDao.save(new Image(1L, "phone.png", 0));
        imageDao.delete(1L, 0);

        assertTrue(imageDao.findByProductId(1L).isEmpty());
    }

    @Test
    void deleteShouldRemoveOnlySpecifiedImage() {
        imageDao.save(new Image(1L, "first.png", 0));
        imageDao.save(new Image(1L, "second.png", 1));

        imageDao.delete(1L, 0);
        assertEquals(List.of(new Image(1L, "second.png", 1)), imageDao.findByProductId(1L));
    }

    @Test
    void deleteShouldNotRemoveImagesOfOtherProducts() {
        imageDao.save(new Image(1L, "first.png", 0));
        imageDao.save(new Image(2L, "second.png", 0));

        imageDao.delete(1L, 0);
        assertEquals(List.of(new Image(2L, "second.png", 0)), imageDao.findByProductId(2L));
    }
}
