package ftv.market.payments.service;

import ftv.market.common.messaging.Topics;
import ftv.market.payments.repository.OutboxRepository;
import ftv.market.payments.repository.OutboxRepository.OutboxMessage;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class OutboxRelayTest {

    private final OutboxRepository outbox = mock(OutboxRepository.class);
    private final KafkaTemplate<String, String> kafkaTemplate = mock(KafkaTemplate.class);
    private final OutboxRelay relay = new OutboxRelay(outbox, kafkaTemplate);

    @Test
    void publishesPendingMessagesAndMarksThemSent() {
        OutboxMessage message = new OutboxMessage(1L, Topics.PAYMENT_RESULT, "o1", "{}");
        when(outbox.claimNext(anyInt())).thenReturn(Optional.of(message), Optional.empty());
        CompletableFuture<SendResult<String, String>> sent = CompletableFuture.completedFuture(null);
        when(kafkaTemplate.send(Topics.PAYMENT_RESULT, "o1", "{}")).thenReturn(sent);

        relay.relay();

        verify(kafkaTemplate).send(Topics.PAYMENT_RESULT, "o1", "{}");
        verify(outbox).markSent(1L);
        verify(outbox, never()).release(anyLong(), anyInt());
    }

    @Test
    void releasesFailedMessageAndContinuesWithNext() {
        OutboxMessage failed = new OutboxMessage(2L, Topics.PAYMENT_RESULT, "o2", "{}");
        OutboxMessage next = new OutboxMessage(3L, Topics.PAYMENT_RESULT, "o3", "{}");
        when(outbox.claimNext(anyInt()))
                .thenReturn(Optional.of(failed), Optional.of(next), Optional.empty());
        when(kafkaTemplate.send(Topics.PAYMENT_RESULT, "o2", "{}"))
                .thenReturn(CompletableFuture.failedFuture(new RuntimeException("broker down")));
        when(kafkaTemplate.send(Topics.PAYMENT_RESULT, "o3", "{}"))
                .thenReturn(CompletableFuture.completedFuture(null));

        relay.relay();

        verify(outbox, never()).markSent(2L);
        verify(outbox).release(eq(2L), anyInt());
        verify(outbox).markSent(3L);
    }
}
