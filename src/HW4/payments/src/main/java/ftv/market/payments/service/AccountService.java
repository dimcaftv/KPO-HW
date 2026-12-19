package ftv.market.payments.service;

import ftv.market.common.dto.AccountDto;
import ftv.market.common.model.Money;
import ftv.market.common.model.UserId;
import ftv.market.payments.repository.AccountRepository;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;

@Service
public class AccountService {

    private final AccountRepository accounts;

    public AccountService(AccountRepository accounts) {
        this.accounts = accounts;
    }

    @Transactional
    public AccountDto create(String userId) {
        String id = new UserId(userId).value();
        try {
            accounts.create(id);
        } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "account already exists for user " + id);
        }
        return new AccountDto(id, Money.zero().value());
    }

    @Transactional
    public AccountDto topUp(String userId, BigDecimal amount) {
        String id = new UserId(userId).value();
        Money value = Money.positive(amount);
        Money balance = accounts.topUp(id, value)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "account not found for user " + id));
        return new AccountDto(id, balance.value());
    }

    @Transactional(readOnly = true)
    public AccountDto get(String userId) {
        String id = new UserId(userId).value();
        Money balance = accounts.findBalance(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "account not found for user " + id));
        return new AccountDto(id, balance.value());
    }
}
