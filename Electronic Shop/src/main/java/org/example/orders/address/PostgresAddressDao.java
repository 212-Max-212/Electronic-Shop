package org.example.orders.address;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.NoSuchElementException;

@Repository
public class PostgresAddressDao implements AddressDao {

    private final JdbcTemplate jdbcTemplate;

    public PostgresAddressDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Address> addressRowMapper = (rs, rowNum) ->
            new Address(
                    rs.getLong("id"),
                    rs.getLong("user_id"),
                    rs.getString("street"),
                    rs.getString("house_number"),
                    rs.getString("city"),
                    rs.getString("postal_code"),
                    rs.getString("country_code"),
                    rs.getBoolean("active")
            );

    private void validateFields(Address a) {
        requireText(a.street(), "Street");
        requireText(a.houseNumber(), "House number");
        requireText(a.city(), "City");
        requireText(a.postalCode(), "Postal code");

        if (a.countryCode() == null || !a.countryCode().matches("[A-Z]{2}"))
            throw new IllegalArgumentException("Country code must be 2 uppercase letters");
    }

    private void requireText(String value, String field) {
        if (value == null || value.isBlank())
            throw new IllegalArgumentException(field + " cannot be blank");
    }

    private void updateActiveStatus(Long id, boolean active) {
        validateId(id);

        String sql = """
                UPDATE address
                SET active = ?
                WHERE id = ?
                """;

        int updated = jdbcTemplate.update(sql, active, id);

        if (updated == 0)
            throw new NoSuchElementException("Address with id: " + id + " not found");
    }

    private void validateId(Long id) {
        if (id == null || id <= 0)
            throw new IllegalArgumentException("Address id must be positive");
    }

    private void validateUserId(Long userId) {
        if (userId == null || userId <= 0)
            throw new IllegalArgumentException("User id must be positive");
    }

    @Override
    public Address create(Address address) {
        if (address == null)
            throw new IllegalArgumentException("Address cannot be null");
        if (address.id() != null)
            throw new IllegalArgumentException("New address cannot already have an id");

        validateFields(address);
        validateUserId(address.userId());

        String sql = """
                INSERT INTO address (
                    user_id, street, house_number, city,
                    postal_code, country_code, active
                )
                VALUES (?, ?, ?, ?, ?, ?, ?)
                RETURNING id
                """;

        Long id = jdbcTemplate.queryForObject(
                sql,
                Long.class,
                address.userId(),
                address.street(),
                address.houseNumber(),
                address.city(),
                address.postalCode(),
                address.countryCode(),
                true
        );

        if (id == null)
            throw new IllegalStateException("Failed to create address");

        return findById(id);
    }

    @Override
    public Address findById(Long id) {
        validateId(id);

        String sql = """
                SELECT *
                FROM address
                WHERE id = ?
                """;

        try {
            return jdbcTemplate.queryForObject(sql, addressRowMapper, id);
        } catch (EmptyResultDataAccessException e) {
            throw new NoSuchElementException("Address with id: " + id + " not found");
        }
    }

    @Override
    public List<Address> findByUserId(Long userId) {
        validateUserId(userId);

        String sql = """
                SELECT *
                FROM address
                WHERE user_id = ?
                ORDER BY id
                """;

        return jdbcTemplate.query(sql, addressRowMapper, userId);
    }

    @Override
    public List<Address> findActiveByUserId(Long userId) {
        validateUserId(userId);

        String sql = """
                SELECT *
                FROM address
                WHERE user_id = ?
                  AND active = TRUE
                ORDER BY id
                """;

        return jdbcTemplate.query(sql, addressRowMapper, userId);
    }

    @Override
    public List<Address> findAll() {
        String sql = """
                SELECT *
                FROM address
                ORDER BY id
                """;

        return jdbcTemplate.query(sql, addressRowMapper);
    }

    @Override
    public void update(Address address) {
        if (address == null)
            throw new IllegalArgumentException("Address cannot be null");

        validateFields(address);
        validateId(address.id());
        validateUserId(address.userId());

        String sql = """
                UPDATE address
                SET street = ?,
                    house_number = ?,
                    city = ?,
                    postal_code = ?,
                    country_code = ?,
                    active = ?
                WHERE id = ?
                """;

        int updated = jdbcTemplate.update(
                sql,
                address.street(),
                address.houseNumber(),
                address.city(),
                address.postalCode(),
                address.countryCode(),
                address.active(),
                address.id()
        );

        if (updated == 0)
            throw new NoSuchElementException("Address with id: " + address.id() + " not found");
    }

    @Override
    public void deactivate(Long id) {
        updateActiveStatus(id, false);
    }

    @Override
    public void reactivate(Long id) {
        updateActiveStatus(id, true);
    }
}
