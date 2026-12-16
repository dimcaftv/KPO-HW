package ftv.market.gateway.controller;

import ftv.market.common.dto.CreateOrderRequest;
import ftv.market.common.dto.OrderDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Tag(name = "Orders")
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Operation(summary = "Create an order (starts the payment asynchronously)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderDto create(@RequestBody CreateOrderRequest request) {
        throw notImplemented();
    }

    @Operation(summary = "List orders of the user")
    @GetMapping
    public List<OrderDto> list(@RequestParam String userId) {
        throw notImplemented();
    }

    @Operation(summary = "Get the order status")
    @GetMapping("/{orderId}")
    public OrderDto get(@PathVariable String orderId) {
        throw notImplemented();
    }

    private static ResponseStatusException notImplemented() {
        return new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "not implemented yet");
    }
}
