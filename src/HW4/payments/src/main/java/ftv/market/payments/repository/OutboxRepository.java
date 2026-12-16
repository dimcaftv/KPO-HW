package ftv.market.payments.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class OutboxRepository {

    public record OutboxMessage(long id, String topic, String messageKey, String payload) {
    }

    private final JdbcTemplate jdbc;

    public OutboxRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void insert(String topic, String messageKey, String payload) {
        jdbc.update(
                "INSERT INTO outbox (topic, message_key, payload) VALUES (?, ?, ?)",
                topic, messageKey, payload
        );
    }

    public List<OutboxMessage> lockPending(int limit) {
        return jdbc.query(
                "SELECT id, topic, message_key, payload FROM outbox "
                        + "WHERE sent_at IS NULL ORDER BY id LIMIT ? FOR UPDATE SKIP LOCKED",
                (rs, rowNum) -> new OutboxMessage(
                        rs.getLong("id"),
                        rs.getString("topic"),
                        rs.getString("message_key"),
                        rs.getString("payload")
                ),
                limit
        );
    }

    public void markSent(long id) {
        jdbc.update("UPDATE outbox SET sent_at = now() WHERE id = ?", id);
    }
}
