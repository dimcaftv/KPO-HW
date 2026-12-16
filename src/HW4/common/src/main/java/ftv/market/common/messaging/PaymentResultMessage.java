package ftv.market.common.messaging;

/**
 * Payment outcome produced by Payments Service (transactional outbox)
 * and consumed by Order Service to finalize the order status.
 * {@code reason} is a machine-readable cause for FAIL (e.g. NO_ACCOUNT,
 * INSUFFICIENT_FUNDS); null on SUCCESS.
 */
public record PaymentResultMessage(
        String orderId,
        String userId,
        PaymentResult result,
        String reason
) {
}
