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

    public PostgresBrandDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Brand> brandRowMapper = (rs, rowNum) ->
            new Brand(
                    rs.getLong("id"),
                    rs.getString("name")
            );

    @Override
    public Brand create(Brand brand) {
        if (brand.id() != null && brand.id() != 0L) {
            throw new IllegalArgumentException("Brand already exists");
        }

        String sql = """
                INSERT INTO brand (name)
                VALUES (?)
                RETURNING *
                """;

        return jdbcTemplate.queryForObject(
                sql,
                brandRowMapper,
                brand.name()
        );
    }

    @Override
    public Brand findById(Long id) {
        String sql = "SELECT * FROM brand WHERE id = ?";

        List<Brand> brands = jdbcTemplate.query(sql, brandRowMapper, id);
        if (brands.isEmpty()) throw new NoSuchElementException("Brand with id: " + id + " not found");

        return brands.getFirst();
    }

    @Override
    public Brand findByName(String name) {
        String sql = "SELECT * FROM brand WHERE name = ?";

        List<Brand> brands = jdbcTemplate.query(sql, brandRowMapper, name);
        if (brands.isEmpty()) throw new NoSuchElementException("Brand " + name + " not found");

        return brands.getFirst();
    }

    @Override
    public List<Brand> findAll() {
        String sql = "SELECT * FROM brand ORDER BY name";

        return jdbcTemplate.query(sql, brandRowMapper);
    }

    @Override
    @Transactional
    public void update(Brand brand) {
        String sql = """
                UPDATE brand
                SET name = ?
                WHERE id = ?
                """;

        int updated = jdbcTemplate.update(
                sql,
                brand.name(),
                brand.id()
        );

        if (updated == 0) throw new NoSuchElementException("Brand with id: " + brand.id() + " not found");
    }

    @Override
    public void delete(Long id) {
        String sql = "DELETE FROM brand WHERE id = ?";

        int deleted = jdbcTemplate.update(sql, id);

        if (deleted == 0) throw new NoSuchElementException("Brand with id: " + id + " not found");
    }
}