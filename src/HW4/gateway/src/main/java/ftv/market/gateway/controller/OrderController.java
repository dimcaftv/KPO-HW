package ftv.market.gateway.controller;

import ftv.market.common.dto.CreateOrderRequest;
import ftv.market.common.dto.OrderDto;
import ftv.market.gateway.client.OrdersClient;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Orders")
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrdersClient ordersClient;

    public OrderController(OrdersClient ordersClient) {
        this.ordersClient = ordersClient;
    }

    @Operation(summary = "Create an order (starts the payment asynchronously)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderDto create(@RequestBody CreateOrderRequest request) {
        return ordersClient.create(request);
    }

    @Operation(summary = "List orders of the user")
    @GetMapping
    public List<OrderDto> list(@RequestParam String userId) {
        return ordersClient.list(userId);
    }

    @Operation(summary = "Get the order status")
    @GetMapping("/{orderId}")
    public OrderDto get(@PathVariable String orderId, @RequestParam String userId) {
        return ordersClient.get(orderId, userId);
    }
}
