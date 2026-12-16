package ftv.market.orders.service;

import ftv.market.common.messaging.Topics;
import ftv.market.orders.repository.OutboxRepository;
import ftv.market.orders.repository.OutboxRepository.OutboxMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.SimpleTransactionStatus;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

class OutboxRelayTest {

    private final OutboxRepository outbox = mock(OutboxRepository.class);
    private final KafkaTemplate<String, String> kafkaTemplate = mock(KafkaTemplate.class);
    private final PlatformTransactionManager transactionManager = mock(PlatformTransactionManager.class);
    private OutboxRelay relay;

    @BeforeEach
    void setUp() {
        when(transactionManager.getTransaction(any())).thenReturn(new SimpleTransactionStatus());
        relay = new OutboxRelay(outbox, kafkaTemplate, transactionManager);
    }

    @Test
    void publishesPendingMessagesAndMarksThemSent() {
        OutboxMessage message = new OutboxMessage(1L, Topics.ORDER_PAYMENT_REQUEST, "o1", "{}");
        when(outbox.lockPending(100)).thenReturn(List.of(message));
        CompletableFuture<SendResult<String, String>> sent = CompletableFuture.completedFuture(null);
        when(kafkaTemplate.send(Topics.ORDER_PAYMENT_REQUEST, "o1", "{}")).thenReturn(sent);

        relay.relay();

        verify(kafkaTemplate).send(Topics.ORDER_PAYMENT_REQUEST, "o1", "{}");
        verify(outbox).markSent(1L);
        verify(transactionManager).commit(any());
    }

    @Test
    void rollsBackWhenPublishingFails() {
        OutboxMessage message = new OutboxMessage(2L, Topics.ORDER_PAYMENT_REQUEST, "o2", "{}");
        when(outbox.lockPending(100)).thenReturn(List.of(message));
        when(kafkaTemplate.send(Topics.ORDER_PAYMENT_REQUEST, "o2", "{}"))
                .thenReturn(CompletableFuture.failedFuture(new RuntimeException("broker down")));

        relay.relay();

        verify(outbox, never()).markSent(anyLong());
        verify(transactionManager).rollback(any());
    }
}
