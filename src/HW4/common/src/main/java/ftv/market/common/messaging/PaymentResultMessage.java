package ftv.market.common.messaging;


public record PaymentResultMessage(
        String orderId,
        String userId,
        PaymentResult result,
        PaymentFailureReason reason
) {
}
