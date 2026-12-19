package ftv.market.payments.repository;

import ftv.market.common.money.Money;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class AccountRepository {

    private final JdbcTemplate jdbc;

    public AccountRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void create(String userId) {
        jdbc.update("INSERT INTO accounts (user_id, balance) VALUES (?, 0)", userId);
    }

    public Optional<Money> findBalance(String userId) {
        return jdbc.query(
                "SELECT balance FROM accounts WHERE user_id = ?",
                (rs, rowNum) -> new Money(rs.getBigDecimal(1)),
                userId
        ).stream().findFirst();
    }

    public Optional<Money> topUp(String userId, Money amount) {
        List<Money> rows = jdbc.query(
                "UPDATE accounts SET balance = balance + ? WHERE user_id = ? RETURNING balance",
                (rs, rowNum) -> new Money(rs.getBigDecimal(1)),
                amount.value(), userId
        );
        return rows.stream().findFirst();
    }

    /**
     * Atomic compare-and-swap debit: succeeds only when the account exists and
     * has enough funds. Concurrent debits can never make the balance negative.
     */
    public boolean debit(String userId, Money amount) {
        int updated = jdbc.update(
                "UPDATE accounts SET balance = balance - ? WHERE user_id = ? AND balance >= ?",
                amount.value(), userId, amount.value()
        );
        return updated == 1;
    }

    public boolean exists(String userId) {
        Boolean exists = jdbc.queryForObject(
                "SELECT EXISTS (SELECT 1 FROM accounts WHERE user_id = ?)",
                Boolean.class,
                userId
        );
        return Boolean.TRUE.equals(exists);
    }
}
