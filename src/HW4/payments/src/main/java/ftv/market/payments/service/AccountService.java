package ftv.market.payments.service;

import ftv.market.common.dto.AccountDto;
import ftv.market.payments.repository.AccountRepository;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class AccountService {

    private final AccountRepository accounts;

    public AccountService(AccountRepository accounts) {
        this.accounts = accounts;
    }

    @Transactional
    public AccountDto create(String userId) {
        String id = requireUserId(userId);
        try {
            accounts.create(id);
        } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "account already exists for user " + id);
        }
        return new AccountDto(id, BigDecimal.ZERO.setScale(2));
    }

    @Transactional
    public AccountDto topUp(String userId, BigDecimal amount) {
        String id = requireUserId(userId);
        BigDecimal value = requireAmount(amount);
        BigDecimal balance = accounts.topUp(id, value)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "account not found for user " + id));
        return new AccountDto(id, balance);
    }

    @Transactional(readOnly = true)
    public AccountDto get(String userId) {
        String id = requireUserId(userId);
        BigDecimal balance = accounts.findBalance(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "account not found for user " + id));
        return new AccountDto(id, balance);
    }

    private static String requireUserId(String userId) {
        if (userId == null || userId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "userId must not be blank");
        }
        return userId.strip();
    }

    static BigDecimal requireAmount(BigDecimal amount) {
        if (amount == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "amount is required");
        }
        if (amount.signum() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "amount must be positive");
        }
        if (amount.stripTrailingZeros().scale() > 2) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "amount must have at most 2 decimal places");
        }
        return amount.setScale(2, RoundingMode.UNNECESSARY);
    }
}
