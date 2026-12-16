package ftv.market.payments.service;

import ftv.market.common.messaging.PaymentRequestMessage;
import ftv.market.common.messaging.PaymentResult;
import ftv.market.common.messaging.PaymentResultMessage;
import ftv.market.common.messaging.Topics;
import ftv.market.payments.repository.AccountRepository;
import ftv.market.payments.repository.InboxRepository;
import ftv.market.payments.repository.OutboxRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class PaymentProcessingServiceTest {

    private final AccountRepository accounts = mock(AccountRepository.class);
    private final InboxRepository inbox = mock(InboxRepository.class);
    private final OutboxRepository outbox = mock(OutboxRepository.class);
    private final ObjectMapper mapper = new JsonMapper();
    private final PaymentProcessingService service =
            new PaymentProcessingService(accounts, inbox, outbox, mapper);

    @Test
    void debitsOnceAndPublishesSuccess() {
        when(inbox.tryInsert(eq("o1"), anyString())).thenReturn(true);
        when(accounts.debit(eq("u1"), any(BigDecimal.class))).thenReturn(true);

        service.process(new PaymentRequestMessage("o1", "u1", new BigDecimal("100.00")));

        verify(accounts).debit("u1", new BigDecimal("100.00"));
        PaymentResultMessage result = captureResult("o1");
        assertEquals(PaymentResult.SUCCESS, result.result());
        assertNull(result.reason());
        assertEquals("u1", result.userId());
    }

    @Test
    void ignoresDuplicateDelivery() {
        when(inbox.tryInsert(eq("o1"), anyString())).thenReturn(false);

        service.process(new PaymentRequestMessage("o1", "u1", new BigDecimal("100.00")));

        verifyNoInteractions(accounts);
        verify(outbox, never()).insert(anyString(), anyString(), anyString());
    }

    @Test
    void failsWhenInsufficientFunds() {
        when(inbox.tryInsert(eq("o1"), anyString())).thenReturn(true);
        when(accounts.debit(eq("u1"), any(BigDecimal.class))).thenReturn(false);
        when(accounts.exists("u1")).thenReturn(true);

        service.process(new PaymentRequestMessage("o1", "u1", new BigDecimal("100.00")));

        PaymentResultMessage result = captureResult("o1");
        assertEquals(PaymentResult.FAIL, result.result());
        assertEquals("INSUFFICIENT_FUNDS", result.reason());
    }

    @Test
    void failsWhenNoAccount() {
        when(inbox.tryInsert(eq("o1"), anyString())).thenReturn(true);
        when(accounts.debit(eq("u1"), any(BigDecimal.class))).thenReturn(false);
        when(accounts.exists("u1")).thenReturn(false);

        service.process(new PaymentRequestMessage("o1", "u1", new BigDecimal("100.00")));

        PaymentResultMessage result = captureResult("o1");
        assertEquals(PaymentResult.FAIL, result.result());
        assertEquals("NO_ACCOUNT", result.reason());
    }

    @Test
    void failsInvalidAmountWithoutTouchingAccounts() {
        when(inbox.tryInsert(eq("o1"), anyString())).thenReturn(true);

        service.process(new PaymentRequestMessage("o1", "u1", BigDecimal.ZERO));

        verifyNoInteractions(accounts);
        PaymentResultMessage result = captureResult("o1");
        assertEquals(PaymentResult.FAIL, result.result());
        assertEquals("INVALID_AMOUNT", result.reason());
    }

    @Test
    void skipsMessageWithoutOrderId() {
        service.process(new PaymentRequestMessage(" ", "u1", new BigDecimal("10")));

        verifyNoInteractions(inbox, accounts, outbox);
    }

    private PaymentResultMessage captureResult(String orderId) {
        ArgumentCaptor<String> payload = ArgumentCaptor.forClass(String.class);
        verify(outbox).insert(eq(Topics.PAYMENT_RESULT), eq(orderId), payload.capture());
        return mapper.readValue(payload.getValue(), PaymentResultMessage.class);
    }
}
