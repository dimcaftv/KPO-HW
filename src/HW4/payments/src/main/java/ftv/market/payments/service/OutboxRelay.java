package ftv.market.payments.service;

import ftv.market.payments.repository.OutboxRepository;
import ftv.market.payments.repository.OutboxRepository.OutboxMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Transactional Outbox relay (part 2): reads unsent outbox rows and publishes
 * them to Kafka. If the process dies between the Kafka send and the DB update,
 * the message is sent again — at-least-once delivery, consumers deduplicate.
 */
@Component
public class OutboxRelay {

    private static final Logger log = LoggerFactory.getLogger(OutboxRelay.class);
    private static final int BATCH_SIZE = 100;
    private static final long SEND_TIMEOUT_SECONDS = 10;

    private final OutboxRepository outbox;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final TransactionTemplate transactionTemplate;

    public OutboxRelay(OutboxRepository outbox,
                       KafkaTemplate<String, String> kafkaTemplate,
                       PlatformTransactionManager transactionManager) {
        this.outbox = outbox;
        this.kafkaTemplate = kafkaTemplate;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    @Scheduled(fixedDelayString = "${payments.outbox.poll-interval-ms:500}")
    public void relay() {
        try {
            transactionTemplate.executeWithoutResult(status -> {
                List<OutboxMessage> batch = outbox.lockPending(BATCH_SIZE);
                for (OutboxMessage message : batch) {
                    send(message);
                    outbox.markSent(message.id());
                }
            });
        } catch (RuntimeException e) {
            log.warn("Outbox relay failed, will retry: {}", e.getMessage());
        }
    }

    private void send(OutboxMessage message) {
        try {
            kafkaTemplate.send(message.topic(), message.messageKey(), message.payload())
                    .get(SEND_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while publishing outbox message " + message.id(), e);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to publish outbox message " + message.id(), e);
        }
    }
}
