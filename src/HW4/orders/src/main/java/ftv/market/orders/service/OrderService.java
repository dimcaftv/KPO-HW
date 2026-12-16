package ftv.market.orders.service;

import ftv.market.common.dto.CreateOrderRequest;
import ftv.market.common.dto.OrderDto;
import ftv.market.common.dto.OrderStatus;
import ftv.market.common.messaging.PaymentRequestMessage;
import ftv.market.common.messaging.Topics;
import ftv.market.orders.repository.OrderRepository;
import ftv.market.orders.repository.OutboxRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.math.RoundingMode;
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
        String userId = requireUserId(request.userId());
        BigDecimal amount = requireAmount(request.amount());
        String id = UUID.randomUUID().toString();

        OrderDto order = new OrderDto(id, userId, amount, request.description(), OrderStatus.NEW);
        orders.insert(order);
        PaymentRequestMessage paymentRequest = new PaymentRequestMessage(id, userId, amount);
        outbox.insert(Topics.ORDER_PAYMENT_REQUEST, id, objectMapper.writeValueAsString(paymentRequest));
        return order;
    }

    @Transactional(readOnly = true)
    public List<OrderDto> list(String userId) {
        return orders.findByUserId(requireUserId(userId));
    }

    @Transactional(readOnly = true)
    public OrderDto get(String orderId) {
        if (orderId == null || orderId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "orderId must not be blank");
        }
        return orders.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "order not found: " + orderId));
    }

    private static String requireUserId(String userId) {
        if (userId == null || userId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "userId must not be blank");
        }
        return userId.strip();
    }

    private static BigDecimal requireAmount(BigDecimal amount) {
        if (amount == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "amount is required");
        }
        if (amount.signum() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "amount must be positive");
        }
        if (amount.stripTrailingZeros().scale() > 2) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "amount must have at most 2 decimal places");
        }
        return amount.setScale(2, RoundingMode.UNNECESSARY);
    }
}
