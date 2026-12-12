package org.example.brand;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Repository
public class PostgresBrandDao implements BrandDao {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Brand> brandRowMapper = (rs, rowNum) ->
            new Brand(rs.getLong("id"), rs.getString("name"));

    public PostgresBrandDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private void requireName(Brand brand) {
        if (brand.name() == null || brand.name().isBlank())
            throw new IllegalArgumentException("Brand name cannot be blank");
    }

    @Override
    public Brand create(Brand brand) {
        if (brand == null)
            throw new IllegalArgumentException("Brand cannot be null");
        if (brand.id() != null && brand.id() != 0L)
            throw new IllegalArgumentException("New brand cannot already have an id");
        requireName(brand);

        // RETURNING gives us the database-generated id without a second query.
        String sql = """
                INSERT INTO brand (name)
                VALUES (?)
                RETURNING id, name
                """;
        return jdbcTemplate.queryForObject(sql, brandRowMapper, brand.name());
    }

    @Override
    public Brand findById(Long id) {
        String sql = "SELECT id, name FROM brand WHERE id = ?";
        List<Brand> result = jdbcTemplate.query(sql, brandRowMapper, id);

        if (result.isEmpty())
            throw new NoSuchElementException("Brand with id: " + id + " not found");

        return result.getFirst();
    }

    @Override
    public Brand findByName(String name) {
        String sql = "SELECT id, name FROM brand WHERE LOWER(name) = LOWER(?)";
        List<Brand> result = jdbcTemplate.query(sql, brandRowMapper, name);

        if (result.isEmpty())
            throw new NoSuchElementException("Brand " + name + " not found");

        return result.getFirst();
    }

    @Override
    public List<Brand> findAll() {
        String sql = "SELECT id, name FROM brand ORDER BY name";
        return jdbcTemplate.query(sql, brandRowMapper);
    }

    @Override
    @Transactional
    public void update(Brand brand) {
        if (brand == null || brand.id() == null || brand.id() == 0L)
            throw new IllegalArgumentException("Updated brand must have an id");
        requireName(brand);

        String sql = "UPDATE brand SET name = ? WHERE id = ?";
        int updated = jdbcTemplate.update(sql, brand.name(), brand.id());

        if (updated == 0)
            throw new NoSuchElementException("Brand with id: " + brand.id() + " not found");
    }

    @Override
    public void delete(Long id) {
        int deleted = jdbcTemplate.update("DELETE FROM brand WHERE id = ?", id);

        if (deleted == 0)
            throw new NoSuchElementException("Brand with id: " + id + " not found");
    }
}