package ftv.market.payments.service;

import ftv.market.payments.repository.OutboxRepository;
import ftv.market.payments.repository.OutboxRepository.OutboxMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * Transactional Outbox relay (part 2): claims one pending row at a time with a
 * lease, publishes it to Kafka outside any database transaction and marks it
 * sent. Failed rows are released for retry without blocking the rest of the
 * outbox. If the process dies between the Kafka send and the DB update, the
 * lease expires and the message is sent again -- at-least-once delivery.
 */
@Component
public class OutboxRelay {

    private static final Logger log = LoggerFactory.getLogger(OutboxRelay.class);
    private static final int BATCH_SIZE = 100;
    private static final int LEASE_SECONDS = 30;
    private static final int RETRY_DELAY_SECONDS = 5;
    private static final long SEND_TIMEOUT_SECONDS = 10;

    private final OutboxRepository outbox;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public OutboxRelay(OutboxRepository outbox, KafkaTemplate<String, String> kafkaTemplate) {
        this.outbox = outbox;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Scheduled(fixedDelayString = "${payments.outbox.poll-interval-ms:500}")
    public void relay() {
        for (int i = 0; i < BATCH_SIZE; i++) {
            Optional<OutboxMessage> claimed;
            try {
                claimed = outbox.claimNext(LEASE_SECONDS);
            } catch (RuntimeException e) {
                log.warn("Failed to claim outbox message, will retry", e);
                return;
            }
            if (claimed.isEmpty()) {
                return;
            }
            send(claimed.get());
        }
    }

    private void send(OutboxMessage message) {
        try {
            kafkaTemplate.send(message.topic(), message.messageKey(), message.payload())
                    .get(SEND_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            outbox.markSent(message.id());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            release(message, e);
        } catch (Exception e) {
            release(message, e);
        }
    }

    private void release(OutboxMessage message, Exception cause) {
        log.warn("Failed to publish outbox message {}, will retry", message.id(), cause);
        try {
            outbox.release(message.id(), RETRY_DELAY_SECONDS);
        } catch (RuntimeException releaseError) {
            log.warn("Failed to release outbox message {}", message.id(), releaseError);
        }
    }
}
