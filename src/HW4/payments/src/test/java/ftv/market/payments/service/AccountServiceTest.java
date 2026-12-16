package ftv.market.payments.service;

import ftv.market.common.dto.AccountDto;
import ftv.market.payments.repository.AccountRepository;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class AccountServiceTest {

    private final AccountRepository accounts = mock(AccountRepository.class);
    private final AccountService service = new AccountService(accounts);

    @Test
    void createsAccountWithZeroBalance() {
        AccountDto dto = service.create(" u1 ");

        assertEquals("u1", dto.userId());
        assertEquals(0, dto.balance().compareTo(BigDecimal.ZERO));
        verify(accounts).create("u1");
    }

    @Test
    void rejectsDuplicateAccount() {
        doThrow(new DuplicateKeyException("dup")).when(accounts).create("u1");

        ResponseStatusException e = assertThrows(ResponseStatusException.class, () -> service.create("u1"));

        assertEquals(HttpStatus.CONFLICT, e.getStatusCode());
    }

    @Test
    void rejectsBlankUserId() {
        ResponseStatusException e = assertThrows(ResponseStatusException.class, () -> service.create(" "));

        assertEquals(HttpStatus.BAD_REQUEST, e.getStatusCode());
        verifyNoInteractions(accounts);
    }

    @Test
    void topsUpAccount() {
        when(accounts.topUp("u1", new BigDecimal("50.00")))
                .thenReturn(Optional.of(new BigDecimal("150.00")));

        AccountDto dto = service.topUp("u1", new BigDecimal("50"));

        assertEquals(new BigDecimal("150.00"), dto.balance());
        verify(accounts).topUp("u1", new BigDecimal("50.00"));
    }

    @Test
    void rejectsNonPositiveAmount() {
        assertBadRequest(() -> service.topUp("u1", BigDecimal.ZERO));
        assertBadRequest(() -> service.topUp("u1", new BigDecimal("-5")));
        verifyNoInteractions(accounts);
    }

    @Test
    void rejectsAmountWithTooManyDecimals() {
        assertBadRequest(() -> service.topUp("u1", new BigDecimal("1.005")));
        verifyNoInteractions(accounts);
    }

    @Test
    void returnsNotFoundWhenAccountMissing() {
        when(accounts.findBalance("u9")).thenReturn(Optional.empty());

        ResponseStatusException e = assertThrows(ResponseStatusException.class, () -> service.get("u9"));

        assertEquals(HttpStatus.NOT_FOUND, e.getStatusCode());
    }

    private static void assertBadRequest(org.junit.jupiter.api.function.Executable action) {
        ResponseStatusException e = assertThrows(ResponseStatusException.class, action);
        assertEquals(HttpStatus.BAD_REQUEST, e.getStatusCode());
    }
}
