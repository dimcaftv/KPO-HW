package ftv.market.common.messaging;

/**
 * Payment outcome produced by Payments Service (transactional outbox)
 * and consumed by Order Service to finalize the order status.
 * {@code reason} is null on SUCCESS and set on FAIL.
 */
public record PaymentResultMessage(
        String orderId,
        String userId,
        PaymentResult result,
        PaymentFailureReason reason
) {
}
