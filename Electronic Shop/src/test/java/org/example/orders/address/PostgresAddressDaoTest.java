package org.example.orders.address;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import javax.sql.DataSource;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class PostgresAddressDaoTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    private PostgresAddressDao addressDao;

    @BeforeEach
    void setUp() {
        DataSource dataSource = new DriverManagerDataSource(
                postgres.getJdbcUrl(),
                postgres.getUsername(),
                postgres.getPassword()
        );

        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        addressDao = new PostgresAddressDao(jdbcTemplate);

        jdbcTemplate.execute("DROP TABLE IF EXISTS address");

        jdbcTemplate.execute("""
                CREATE TABLE address (
                    id BIGSERIAL PRIMARY KEY,
                    user_id BIGINT NOT NULL,
                    street VARCHAR(100),
                    house_number VARCHAR(20),
                    city VARCHAR(100),
                    postal_code VARCHAR(20),
                    country_code VARCHAR(2),
                    active BOOLEAN NOT NULL DEFAULT TRUE
                )
                """);
    }

    private Address createAddress(Long userId, String street, boolean active) {
        return new Address(
                null,
                userId,
                street,
                "15",
                "Kosice",
                "04001",
                "SK",
                active
        );
    }

    @Test
    void createShouldSaveAddress() {
        Address created = addressDao.create(createAddress(1L, "Hlavna", true));

        assertNotNull(created.id());
        assertEquals(1L, created.userId());
        assertEquals("Hlavna", created.street());
        assertEquals("15", created.houseNumber());
        assertEquals("Kosice", created.city());
        assertEquals("04001", created.postalCode());
        assertEquals("SK", created.countryCode());
        assertTrue(created.active());
    }

    @Test
    void createShouldRejectNullAddress() {
        assertThrows(IllegalArgumentException.class, () -> addressDao.create(null));
    }

    @Test
    void createShouldRejectInvalidUserId() {
        assertThrows(
                IllegalArgumentException.class, () -> addressDao.create(createAddress(0L, "Hlavna", true))
        );

        assertThrows(
                IllegalArgumentException.class, () -> addressDao.create(createAddress(null, "Hlavna", true))
        );
    }

    @Test
    void findByIdShouldReturnAddress() {
        Address created = addressDao.create(createAddress(1L, "Hlavna", true));
        Address found = addressDao.findById(created.id());

        assertEquals(created, found);
    }

    @Test
    void findByIdShouldThrowWhenAddressDoesNotExist() {
        assertThrows(NoSuchElementException.class, () -> addressDao.findById(999L));
    }

    @Test
    void findByIdShouldRejectInvalidId() {
        assertThrows(IllegalArgumentException.class, () -> addressDao.findById(null));
        assertThrows(IllegalArgumentException.class, () -> addressDao.findById(0L));
    }

    @Test
    void findByUserIdShouldReturnOnlyUsersAddresses() {
        addressDao.create(createAddress(1L, "Hlavna", true));
        addressDao.create(createAddress(2L, "Mlynska", true));
        addressDao.create(createAddress(1L, "Trieda SNP", false));

        List<Address> addresses = addressDao.findByUserId(1L);

        assertEquals(2, addresses.size());
        assertTrue(addresses.stream().allMatch(a -> a.userId().equals(1L)));
        assertEquals("Hlavna", addresses.get(0).street());
        assertEquals("Trieda SNP", addresses.get(1).street());
    }

    @Test
    void findByUserIdShouldRejectInvalidUserId() {
        assertThrows(IllegalArgumentException.class, () -> addressDao.findByUserId(null));
        assertThrows(IllegalArgumentException.class, () -> addressDao.findByUserId(0L));
    }

    @Test
    void findAllShouldReturnAllAddresses() {
        addressDao.create(createAddress(1L, "Hlavna", true));
        addressDao.create(createAddress(2L, "Mlynska", false));

        List<Address> addresses = addressDao.findAll();

        assertEquals(2, addresses.size());
        assertEquals("Hlavna", addresses.get(0).street());
        assertEquals("Mlynska", addresses.get(1).street());
    }

    @Test
    void updateShouldModifyAddressButKeepOwner() {
        Address created = addressDao.create(createAddress(1L, "Hlavna", true));

        Address updated = new Address(
                created.id(),
                2L,
                "Mlynska",
                "20",
                "Presov",
                "08001",
                "SK",
                false
        );

        addressDao.update(updated);
        assertEquals(updated.withUserId(1L), addressDao.findById(created.id()));
    }

    @Test
    void updateShouldRejectNullAddress() {
        assertThrows(IllegalArgumentException.class, () -> addressDao.update(null));
    }

    @Test
    void updateShouldRejectInvalidIds() {
        Address address = createAddress(1L, "Hlavna", true);

        assertThrows(IllegalArgumentException.class, () -> addressDao.update(address));
        assertThrows(IllegalArgumentException.class, () -> addressDao.update(address.withId(1L).withUserId(0L)));
    }

    @Test
    void updateShouldThrowWhenAddressDoesNotExist() {
        Address address = new Address(
                999L,
                1L,
                "Hlavna",
                "15",
                "Kosice",
                "04001",
                "SK",
                true
        );

        assertThrows(NoSuchElementException.class, () -> addressDao.update(address));
    }

    @Test
    void deactivateShouldSetAddressInactive() {
        Address created = addressDao.create(createAddress(1L, "Hlavna", true));

        addressDao.deactivate(created.id());
        assertFalse(addressDao.findById(created.id()).active());
    }

    @Test
    void reactivateShouldSetAddressActive() {
        Address created = addressDao.create(createAddress(1L, "Hlavna", false));

        addressDao.reactivate(created.id());
        assertTrue(addressDao.findById(created.id()).active());
    }

    @Test
    void deactivateAndReactivateShouldRejectInvalidId() {
        assertThrows(IllegalArgumentException.class, () -> addressDao.deactivate(null));
        assertThrows(IllegalArgumentException.class, () -> addressDao.reactivate(0L));
    }

    @Test
    void deactivateAndReactivateShouldThrowWhenAddressDoesNotExist() {
        assertThrows(NoSuchElementException.class, () -> addressDao.deactivate(999L));
        assertThrows(NoSuchElementException.class, () -> addressDao.reactivate(999L));
    }
}
