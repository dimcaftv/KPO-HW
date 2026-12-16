package ftv.market.common.messaging;

public final class Topics {

    /**
     * Order Service -> Payments Service: a request to charge an order.
     */
    public static final String ORDER_PAYMENT_REQUEST = "order.payment.request";

    /**
     * Payments Service -> Order Service: the result of a payment attempt.
     */
    public static final String PAYMENT_RESULT = "order.payment.result";

    private Topics() {
    }
}
