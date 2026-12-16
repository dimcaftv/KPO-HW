package ftv.market.gateway.controller;

import ftv.market.common.dto.AccountDto;
import ftv.market.common.dto.CreateAccountRequest;
import ftv.market.common.dto.TopUpRequest;
import ftv.market.gateway.client.PaymentsClient;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Accounts")
@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final PaymentsClient paymentsClient;

    public AccountController(PaymentsClient paymentsClient) {
        this.paymentsClient = paymentsClient;
    }

    @Operation(summary = "Create an account for the user")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccountDto create(@RequestBody CreateAccountRequest request) {
        return paymentsClient.create(request);
    }

    @Operation(summary = "Top up the account")
    @PostMapping("/{userId}/top-up")
    public AccountDto topUp(@PathVariable String userId, @RequestBody TopUpRequest request) {
        return paymentsClient.topUp(userId, request);
    }

    @Operation(summary = "Get the account balance")
    @GetMapping("/{userId}")
    public AccountDto get(@PathVariable String userId) {
        return paymentsClient.get(userId);
    }
}
