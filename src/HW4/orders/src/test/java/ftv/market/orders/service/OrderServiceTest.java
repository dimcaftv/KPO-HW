package ftv.market.orders.service;

import ftv.market.common.dto.CreateOrderRequest;
import ftv.market.common.dto.OrderDto;
import ftv.market.common.dto.OrderStatus;
import ftv.market.common.exceptions.InvalidMoneyException;
import ftv.market.common.exceptions.InvalidUserIdException;
import ftv.market.common.messaging.PaymentRequestMessage;
import ftv.market.common.messaging.Topics;
import ftv.market.orders.repository.OrderRepository;
import ftv.market.orders.repository.OutboxRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class OrderServiceTest {

    private final OrderRepository orders = mock(OrderRepository.class);
    private final OutboxRepository outbox = mock(OutboxRepository.class);
    private final ObjectMapper mapper = new JsonMapper();
    private final OrderService service = new OrderService(orders, outbox, mapper);

    @Test
    void createsNewOrderAndOutboxTaskTogether() {
        OrderDto order = service.create(
                new CreateOrderRequest(" u1 ", new BigDecimal("100"), "book"));

        assertEquals(OrderStatus.NEW, order.status());
        assertEquals("u1", order.userId());
        assertEquals(new BigDecimal("100.00"), order.amount());
        verify(orders).insert(order);

        ArgumentCaptor<String> payload = ArgumentCaptor.forClass(String.class);
        verify(outbox).insert(eq(Topics.ORDER_PAYMENT_REQUEST), eq(order.id()), payload.capture());
        PaymentRequestMessage message = mapper.readValue(payload.getValue(), PaymentRequestMessage.class);
        assertEquals(order.id(), message.orderId());
        assertEquals("u1", message.userId());
        assertEquals(new BigDecimal("100.00"), message.amount());
    }

    @Test
    void rejectsInvalidCreateRequests() {
        assertBadRequest(() -> service.create(null));
        assertInvalidUserId(() -> service.create(new CreateOrderRequest(" ", new BigDecimal("10"), "x")));
        assertInvalidMoney(() -> service.create(new CreateOrderRequest("u1", null, "x")));
        assertInvalidMoney(() -> service.create(new CreateOrderRequest("u1", BigDecimal.ZERO, "x")));
        assertInvalidMoney(() -> service.create(new CreateOrderRequest("u1", new BigDecimal("1.005"), "x")));
        assertInvalidMoney(() -> service.create(
                new CreateOrderRequest("u1", new BigDecimal("100000000000000000"), "x")));
        verifyNoInteractions(orders, outbox);
    }

    @Test
    void rejectsBlankUserIdOnList() {
        assertInvalidUserId(() -> service.list(" "));
        verifyNoInteractions(orders);
    }

    @Test
    void returnsNotFoundWhenOrderMissing() {
        when(orders.findByIdAndUserId("o9", "u1")).thenReturn(Optional.empty());

        ResponseStatusException e = assertThrows(ResponseStatusException.class, () -> service.get("o9", "u1"));

        assertEquals(HttpStatus.NOT_FOUND, e.getStatusCode());
    }

    @Test
    void returnsNotFoundWhenOrderBelongsToAnotherUser() {
        when(orders.findByIdAndUserId("o1", "u2")).thenReturn(Optional.empty());

        ResponseStatusException e = assertThrows(ResponseStatusException.class, () -> service.get("o1", "u2"));

        assertEquals(HttpStatus.NOT_FOUND, e.getStatusCode());
        verify(orders).findByIdAndUserId("o1", "u2");
    }

    @Test
    void createsOrderWithNullDescription() {
        OrderDto order = service.create(new CreateOrderRequest("u1", new BigDecimal("5"), null));

        assertNull(order.description());
        verify(orders).insert(order);
        verify(outbox).insert(eq(Topics.ORDER_PAYMENT_REQUEST), anyString(), anyString());
    }

    private static void assertBadRequest(org.junit.jupiter.api.function.Executable action) {
        ResponseStatusException e = assertThrows(ResponseStatusException.class, action);
        assertEquals(HttpStatus.BAD_REQUEST, e.getStatusCode());
    }

    private static void assertInvalidMoney(org.junit.jupiter.api.function.Executable action) {
        assertThrows(InvalidMoneyException.class, action);
    }

    private static void assertInvalidUserId(org.junit.jupiter.api.function.Executable action) {
        assertThrows(InvalidUserIdException.class, action);
    }
}
