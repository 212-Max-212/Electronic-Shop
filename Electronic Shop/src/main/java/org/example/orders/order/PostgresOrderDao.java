package org.example.orders.order;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;
import java.util.NoSuchElementException;

@Repository
public class PostgresOrderDao implements OrderDao {

    private final JdbcTemplate jdbcTemplate;

    public PostgresOrderDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Order> orderRowMapper = (rs, rowNum) -> {
        Timestamp timestamp = rs.getTimestamp("created_at");

        return new Order(
                rs.getLong("id"),
                rs.getLong("user_id"),
                rs.getLong("address_id"),
                Order.OrderStatus.valueOf(rs.getString("status")),
                rs.getBigDecimal("total"),
                timestamp == null ? null : timestamp.toInstant()
        );
    };

    @Override
    public Order create(Order order) {
        String sql = """
                INSERT INTO orders (user_id, address_id, status_id, total, created_at)
                VALUES (?, ?, ?, ?, ?)
                RETURNING id
                """;

        Long id = jdbcTemplate.queryForObject(
                sql,
                Long.class,
                order.userId(),
                order.addressId(),
                getStatusId(order.status()),
                order.totalPrice(),
                order.createdAt() == null ? null : Timestamp.from(order.createdAt())
        );

        return findById(id);
    }

    @Override
    public Order findById(Long id) {
        String sql = """
                SELECT o.id,
                       o.user_id,
                       o.address_id,
                       s.status,
                       o.total,
                       o.created_at
                FROM orders o
                JOIN status s ON s.id = o.status_id
                WHERE o.id = ?
                """;

        List<Order> orders = jdbcTemplate.query(sql, orderRowMapper, id);
        if (orders.isEmpty())
            throw new NoSuchElementException("Order with id: " + id + " not found");


        return orders.getFirst();
    }

    @Override
    public List<Order> findByUserId(Long userId) {
        String sql = """
                SELECT o.id,
                       o.user_id,
                       o.address_id,
                       s.status,
                       o.total,
                       o.created_at
                FROM orders o
                JOIN status s ON s.id = o.status_id
                     WHERE o.user_id = ?
                     ORDER BY o.created_at DESC, o.id DESC
                """;

        return jdbcTemplate.query(sql, orderRowMapper, userId);
    }

    @Override
    public List<Order> findByStatus(Order.OrderStatus status) {
        String sql = """
                SELECT o.id,
                       o.user_id,
                       o.address_id,
                       s.status,
                       o.total,
                       o.created_at
                FROM orders o
                JOIN status s ON s.id = o.status_id
                     WHERE s.status = ?
                     ORDER BY o.created_at DESC, o.id DESC
                """;

        return jdbcTemplate.query(sql, orderRowMapper, status.name());
    }

    @Override
    public List<Order> findAll() {
        String sql = """
                SELECT o.id,
                       o.user_id,
                       o.address_id,
                       s.status,
                       o.total,
                       o.created_at
                FROM orders o
                JOIN status s ON s.id = o.status_id
                     ORDER BY o.created_at DESC, o.id DESC
                """;

        return jdbcTemplate.query(sql, orderRowMapper);
    }

    @Override
    public void update(Order order) {
        String sql = """
                UPDATE orders
                SET user_id = ?,
                    address_id = ?,
                    status_id = ?,
                    total = ?,
                    created_at = ?
                WHERE id = ?
                """;

        int updated = jdbcTemplate.update(
                sql,
                order.userId(),
                order.addressId(),
                getStatusId(order.status()),
                order.totalPrice(),
                order.createdAt() == null ? null : Timestamp.from(order.createdAt()),
                order.id()
        );

        if (updated == 0)
            throw new NoSuchElementException("Order with id: " + order.id() + " not found");
    }

    @Override
    public void delete(Long id) {
        // Like MemoryOrderDao, deletion means cancellation.
        String sql = """
                UPDATE orders
                SET status_id = ?
                WHERE id = ?
                """;

        int updated = jdbcTemplate.update(sql, getStatusId(Order.OrderStatus.CANCELLED), id);
        if (updated == 0)
            throw new NoSuchElementException("Order with id: " + id + " not found");

    }

    private Long getStatusId(Order.OrderStatus status) {
        String sql = """
                SELECT id
                FROM status
                WHERE status = ?
                """;

        List<Long> ids = jdbcTemplate.query(sql, (rs, rowNum) -> rs.getLong("id"), status.name());
        if (ids.isEmpty())
            throw new IllegalArgumentException("Unknown order status: " + status);

        return ids.getFirst();
    }
}
