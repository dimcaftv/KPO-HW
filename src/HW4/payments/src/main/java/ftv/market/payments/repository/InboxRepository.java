package ftv.market.payments.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class InboxRepository {

    private final JdbcTemplate jdbc;

    public InboxRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * Inserts the message id into the inbox. Returns {@code false} when the id
     * was already processed (duplicate delivery).
     */
    public boolean tryInsert(String messageId, String payload) {
        int rows = jdbc.update(
                "INSERT INTO inbox (message_id, payload) VALUES (?, ?) "
                        + "ON CONFLICT (message_id) DO NOTHING",
                messageId, payload
        );
        return rows == 1;
    }
}
