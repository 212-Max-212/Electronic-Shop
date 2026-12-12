package org.example.orders.order_item;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.NoSuchElementException;

@Repository
public class PostgresOrderItemDao implements OrderItemDao {

    private final JdbcTemplate jdbcTemplate;

    public PostgresOrderItemDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<OrderItem> orderItemRowMapper = (rs, rowNum) ->
            new OrderItem(
                    rs.getLong("order_id"),
                    rs.getLong("product_id"),
                    rs.getString("product_name"),
                    rs.getInt("quantity"),
                    rs.getBigDecimal("price")
            );

    private void validateQuantity(int quantity) {
        if (quantity < 1 || quantity > Short.MAX_VALUE)
            throw new IllegalArgumentException("Quantity must be between 1 and " + Short.MAX_VALUE);
    }

    private void validatePrice(java.math.BigDecimal price) {
        if (price == null || price.signum() < 0)
            throw new IllegalArgumentException("Price must be non-negative");
    }

    @Override
    public OrderItem create(OrderItem item) {
        if (item == null)
            throw new IllegalArgumentException("Order item is required");

        validateQuantity(item.quantity());
        validatePrice(item.price());

        String sql = """
                INSERT INTO order_item (
                    order_id,
                    product_id,
                    product_name,
                    quantity,
                    price
                )
                VALUES (?, ?, ?, ?, ?)
                """;

        jdbcTemplate.update(
                sql,
                item.orderId(),
                item.productId(),
                item.productName(),
                item.quantity(),
                item.price()
        );

        return item;
    }

    @Override
    public OrderItem findByOrderIdAndProductId(Long orderId, Long productId) {
        String sql = """
                SELECT order_id, product_id, product_name, quantity, price
                FROM order_item
                WHERE order_id = ? AND product_id = ?
                """;

        List<OrderItem> items = jdbcTemplate.query(
                sql,
                orderItemRowMapper,
                orderId,
                productId
        );

        if (items.isEmpty())
            throw new NoSuchElementException("Order item not found for order: " + orderId + ", product: " + productId);

        return items.getFirst();
    }

    @Override
    public List<OrderItem> findByOrderId(Long orderId) {
        String sql = """
                SELECT order_id, product_id, product_name, quantity, price
                FROM order_item
                WHERE order_id = ?
                ORDER BY product_name
                """;

        return jdbcTemplate.query(sql, orderItemRowMapper, orderId);
    }

    @Override
    public List<OrderItem> findByProductId(Long productId) {
        String sql = """
                SELECT order_id, product_id, product_name, quantity, price
                FROM order_item
                WHERE product_id = ?
                ORDER BY order_id
                """;

        return jdbcTemplate.query(sql, orderItemRowMapper, productId);
    }

    @Override
    public void update(OrderItem item) {
        if (item == null)
            throw new IllegalArgumentException("Order item is required");

        validateQuantity(item.quantity());
        validatePrice(item.price());

        String sql = """
                UPDATE order_item
                SET product_name = ?,
                    quantity = ?,
                    price = ?
                WHERE order_id = ? AND product_id = ?
                """;

        int updated = jdbcTemplate.update(
                sql,
                item.productName(),
                item.quantity(),
                item.price(),
                item.orderId(),
                item.productId()
        );

        if (updated == 0)
            throw new NoSuchElementException("Order item not found for order: " + item.orderId() + ", product: " + item.productId());
    }

    @Override
    public void delete(Long orderId, Long productId) {
        String sql = """
                DELETE FROM order_item
                WHERE order_id = ? AND product_id = ?
                """;

        int deleted = jdbcTemplate.update(sql, orderId, productId);

        if (deleted == 0)
            throw new NoSuchElementException("Order item not found for order: " + orderId + ", product: " + productId);
    }

    @Override
    public void deleteByOrderId(Long orderId) {
        String sql = "DELETE FROM order_item WHERE order_id = ?";
        jdbcTemplate.update(sql, orderId);
    }
}
