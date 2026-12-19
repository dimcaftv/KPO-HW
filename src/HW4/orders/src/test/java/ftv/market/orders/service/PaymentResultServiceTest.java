package ftv.market.orders.service;

import ftv.market.common.dto.OrderStatus;
import ftv.market.common.messaging.PaymentFailureReason;
import ftv.market.common.messaging.PaymentResult;
import ftv.market.common.messaging.PaymentResultMessage;
import ftv.market.orders.repository.OrderRepository;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

class PaymentResultServiceTest {

    private final OrderRepository orders = mock(OrderRepository.class);
    private final PaymentResultService service = new PaymentResultService(orders);

    @Test
    void finishesOrderOnSuccess() {
        service.process(new PaymentResultMessage("o1", "u1", PaymentResult.SUCCESS, null));

        verify(orders).finishIfNew("o1", "u1", OrderStatus.FINISHED);
    }

    @Test
    void cancelsOrderOnFail() {
        service.process(new PaymentResultMessage(
                "o2", "u1", PaymentResult.FAIL, PaymentFailureReason.INSUFFICIENT_FUNDS));

        verify(orders).finishIfNew("o2", "u1", OrderStatus.CANCELLED);
    }

    @Test
    void ignoresMalformedMessage() {
        service.process(null);
        service.process(new PaymentResultMessage(" ", "u1", PaymentResult.SUCCESS, null));
        service.process(new PaymentResultMessage("o3", "u1", null, null));

        verifyNoInteractions(orders);
    }
}
