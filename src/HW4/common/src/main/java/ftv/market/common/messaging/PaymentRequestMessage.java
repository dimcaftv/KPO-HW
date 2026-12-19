package ftv.market.common.messaging;

import java.math.BigDecimal;

public record PaymentRequestMessage(
        String orderId,
        String userId,
        BigDecimal amount
) {
}
