package ftv.market.payments.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.Optional;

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

    public Optional<OutboxMessage> claimNext(int leaseSeconds) {
        return jdbc.query(
                "UPDATE outbox SET locked_until = now() + (?::integer * interval '1 second') "
                        + "WHERE id = (SELECT id FROM outbox "
                        + "WHERE sent_at IS NULL AND (locked_until IS NULL OR locked_until <= now()) "
                        + "ORDER BY id LIMIT 1 FOR UPDATE SKIP LOCKED) "
                        + "RETURNING id, topic, message_key, payload",
                (rs, rowNum) -> new OutboxMessage(
                        rs.getLong("id"),
                        rs.getString("topic"),
                        rs.getString("message_key"),
                        rs.getString("payload")
                ),
                leaseSeconds
        ).stream().findFirst();
    }

    public void markSent(long id) {
        jdbc.update("UPDATE outbox SET sent_at = now(), locked_until = NULL WHERE id = ?", id);
    }

    public void release(long id, int retryDelaySeconds) {
        jdbc.update(
                "UPDATE outbox SET locked_until = now() + (?::integer * interval '1 second') "
                        + "WHERE id = ? AND sent_at IS NULL",
                retryDelaySeconds, id
        );
    }
}
