package ftv.market.payments.config;

import ftv.market.common.messaging.Topics;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    @Bean
    NewTopic orderPaymentRequestTopic() {
        return TopicBuilder.name(Topics.ORDER_PAYMENT_REQUEST).partitions(1).replicas(1).build();
    }

    @Bean
    NewTopic paymentResultTopic() {
        return TopicBuilder.name(Topics.PAYMENT_RESULT).partitions(1).replicas(1).build();
    }
}
