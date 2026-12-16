package ftv.market.common.messaging;

import java.math.BigDecimal;

/**
 * Payment task produced by Order Service (transactional outbox).
 * {@code orderId} is the idempotency/dedup key: it is charged at most once.
 */
public record PaymentRequestMessage(
        String orderId,
        String userId,
        BigDecimal amount
) {
}
