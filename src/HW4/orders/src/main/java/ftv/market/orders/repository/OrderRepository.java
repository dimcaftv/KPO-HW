package ftv.market.orders.repository;

import ftv.market.common.dto.OrderDto;
import ftv.market.common.dto.OrderStatus;
import ftv.market.common.money.Money;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class OrderRepository {

    private final JdbcTemplate jdbc;

    public OrderRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void insert(OrderDto order) {
        jdbc.update(
                "INSERT INTO orders (id, user_id, amount, description, status) VALUES (?, ?, ?, ?, ?)",
                order.id(), order.userId(), order.amount(), order.description(), order.status().name()
        );
    }

    public Optional<OrderDto> findByIdAndUserId(String id, String userId) {
        return jdbc.query(
                "SELECT id, user_id, amount, description, status FROM orders WHERE id = ? AND user_id = ?",
                OrderRepository::mapRow,
                id, userId
        ).stream().findFirst();
    }

    public List<OrderDto> findByUserId(String userId) {
        return jdbc.query(
                "SELECT id, user_id, amount, description, status FROM orders "
                        + "WHERE user_id = ? ORDER BY created_at DESC, id",
                OrderRepository::mapRow,
                userId
        );
    }

    /**
     * Idempotent status transition: only the first result for an order changes
     * it from NEW, duplicate or late payment results are ignored.
     */
    public boolean finishIfNew(String orderId, String userId, OrderStatus status) {
        int updated = jdbc.update(
                "UPDATE orders SET status = ? WHERE id = ? AND user_id = ? AND status = 'NEW'",
                status.name(), orderId, userId
        );
        return updated == 1;
    }

    private static OrderDto mapRow(java.sql.ResultSet rs, int rowNum) throws java.sql.SQLException {
        return new OrderDto(
                rs.getString("id"),
                rs.getString("user_id"),
                new Money(rs.getBigDecimal("amount")).value(),
                rs.getString("description"),
                OrderStatus.valueOf(rs.getString("status"))
        );
    }
}
