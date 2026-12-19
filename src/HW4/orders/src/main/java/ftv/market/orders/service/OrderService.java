package ftv.market.orders.service;

import ftv.market.common.dto.CreateOrderRequest;
import ftv.market.common.dto.OrderDto;
import ftv.market.common.dto.OrderStatus;
import ftv.market.common.messaging.PaymentRequestMessage;
import ftv.market.common.messaging.Topics;
import ftv.market.common.money.Money;
import ftv.market.common.user.UserId;
import ftv.market.orders.repository.OrderRepository;
import ftv.market.orders.repository.OutboxRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orders;
    private final OutboxRepository outbox;
    private final ObjectMapper objectMapper;

    public OrderService(OrderRepository orders, OutboxRepository outbox, ObjectMapper objectMapper) {
        this.orders = orders;
        this.outbox = outbox;
        this.objectMapper = objectMapper;
    }

    /**
     * Creates the order and the payment task in the same transaction
     * (transactional outbox, part 1).
     */
    @Transactional
    public OrderDto create(CreateOrderRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "request body is required");
        }
        String userId = new UserId(request.userId()).value();
        Money amount = Money.positive(request.amount());
        String id = UUID.randomUUID().toString();

        OrderDto order = new OrderDto(id, userId, amount.value(), request.description(), OrderStatus.NEW);
        orders.insert(order);
        PaymentRequestMessage paymentRequest = new PaymentRequestMessage(id, userId, amount.value());
        outbox.insert(Topics.ORDER_PAYMENT_REQUEST, id, objectMapper.writeValueAsString(paymentRequest));
        return order;
    }

    @Transactional(readOnly = true)
    public List<OrderDto> list(String userId) {
        return orders.findByUserId(new UserId(userId).value());
    }

    @Transactional(readOnly = true)
    public OrderDto get(String orderId, String userId) {
        if (orderId == null || orderId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "orderId must not be blank");
        }
        String ownerId = new UserId(userId).value();
        return orders.findByIdAndUserId(orderId, ownerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "order not found: " + orderId));
    }
}
