package ftv.market.orders.service;

import ftv.market.common.dto.OrderStatus;
import ftv.market.common.messaging.PaymentResult;
import ftv.market.common.messaging.PaymentResultMessage;
import ftv.market.orders.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Applies a payment result to the order. The status transition is conditional
 * ({@code WHERE status = 'NEW'}), so duplicate deliveries are harmless.
 */
@Service
public class PaymentResultService {

    private static final Logger log = LoggerFactory.getLogger(PaymentResultService.class);

    private final OrderRepository orders;

    public PaymentResultService(OrderRepository orders) {
        this.orders = orders;
    }

    @Transactional
    public void process(PaymentResultMessage message) {
        if (message == null || isBlank(message.orderId()) || isBlank(message.userId())
                || message.result() == null) {
            log.warn("Ignoring malformed payment result: {}", message);
            return;
        }
        OrderStatus status = message.result() == PaymentResult.SUCCESS
                ? OrderStatus.FINISHED
                : OrderStatus.CANCELLED;
        boolean updated = orders.finishIfNew(message.orderId(), message.userId(), status);
        if (!updated) {
            log.info("Payment result for order {} ignored (already finalized or unknown)", message.orderId());
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
