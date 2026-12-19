package ftv.market.payments.service;

import ftv.market.common.exceptions.InvalidMoneyException;
import ftv.market.common.messaging.*;
import ftv.market.common.model.Money;
import ftv.market.payments.repository.AccountRepository;
import ftv.market.payments.repository.InboxRepository;
import ftv.market.payments.repository.OutboxRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;

/**
 * Transactional Inbox (step 1) + payment execution (step 2) + transactional
 * Outbox (step 3), all in a single database transaction. A duplicate message
 * (same orderId) is ignored thanks to the inbox primary key, so an order is
 * debited at most once.
 */
@Service
public class PaymentProcessingService {

    private static final Logger log = LoggerFactory.getLogger(PaymentProcessingService.class);

    private final AccountRepository accounts;
    private final InboxRepository inbox;
    private final OutboxRepository outbox;
    private final ObjectMapper objectMapper;

    public PaymentProcessingService(AccountRepository accounts,
                                    InboxRepository inbox,
                                    OutboxRepository outbox,
                                    ObjectMapper objectMapper) {
        this.accounts = accounts;
        this.inbox = inbox;
        this.outbox = outbox;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public void process(PaymentRequestMessage message) {
        if (message == null || isBlank(message.orderId()) || isBlank(message.userId())) {
            log.warn("Ignoring malformed payment request without orderId/userId: {}", message);
            return;
        }

        boolean firstDelivery = inbox.tryInsert(message.orderId(), objectMapper.writeValueAsString(message));
        if (!firstDelivery) {
            log.info("Duplicate payment request for order {} ignored", message.orderId());
            return;
        }

        PaymentResult result;
        PaymentFailureReason reason;
        Money amount = parsePositiveAmount(message.amount());
        if (amount == null) {
            result = PaymentResult.FAIL;
            reason = PaymentFailureReason.INVALID_AMOUNT;
        } else if (accounts.debit(message.userId(), amount)) {
            result = PaymentResult.SUCCESS;
            reason = null;
        } else {
            result = PaymentResult.FAIL;
            reason = accounts.exists(message.userId())
                    ? PaymentFailureReason.INSUFFICIENT_FUNDS
                    : PaymentFailureReason.NO_ACCOUNT;
        }

        PaymentResultMessage resultMessage = new PaymentResultMessage(
                message.orderId(), message.userId(), result, reason);
        outbox.insert(Topics.PAYMENT_RESULT, message.orderId(),
                objectMapper.writeValueAsString(resultMessage));
    }

    private static Money parsePositiveAmount(BigDecimal amount) {
        try {
            return Money.positive(amount);
        } catch (InvalidMoneyException e) {
            return null;
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
