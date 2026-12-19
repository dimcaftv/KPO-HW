package ftv.market.orders.controller;

import ftv.market.common.dto.CreateOrderRequest;
import ftv.market.common.dto.OrderDto;
import ftv.market.orders.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Orders")
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @Operation(summary = "Create an order (starts the payment asynchronously)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderDto create(@RequestBody CreateOrderRequest request) {
        return orderService.create(request);
    }

    @Operation(summary = "List orders of the user")
    @GetMapping
    public List<OrderDto> list(@RequestParam String userId) {
        return orderService.list(userId);
    }

    @Operation(summary = "Get the order status")
    @GetMapping("/{orderId}")
    public OrderDto get(@PathVariable String orderId, @RequestParam String userId) {
        return orderService.get(orderId, userId);
    }
}
