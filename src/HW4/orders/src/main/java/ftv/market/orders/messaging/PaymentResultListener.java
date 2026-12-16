package ftv.market.orders.messaging;

import ftv.market.common.messaging.PaymentResultMessage;
import ftv.market.common.messaging.Topics;
import ftv.market.orders.service.PaymentResultService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PaymentResultListener {

    private final PaymentResultService paymentResultService;

    public PaymentResultListener(PaymentResultService paymentResultService) {
        this.paymentResultService = paymentResultService;
    }

    @KafkaListener(topics = Topics.PAYMENT_RESULT)
    public void onPaymentResult(PaymentResultMessage message) {
        paymentResultService.process(message);
    }
}
