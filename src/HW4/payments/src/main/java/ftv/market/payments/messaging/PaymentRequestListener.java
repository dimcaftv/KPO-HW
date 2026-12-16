package ftv.market.payments.messaging;

import ftv.market.common.messaging.PaymentRequestMessage;
import ftv.market.common.messaging.Topics;
import ftv.market.payments.service.PaymentProcessingService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PaymentRequestListener {

    private final PaymentProcessingService paymentProcessingService;

    public PaymentRequestListener(PaymentProcessingService paymentProcessingService) {
        this.paymentProcessingService = paymentProcessingService;
    }

    @KafkaListener(topics = Topics.ORDER_PAYMENT_REQUEST)
    public void onPaymentRequest(PaymentRequestMessage message) {
        paymentProcessingService.process(message);
    }
}
