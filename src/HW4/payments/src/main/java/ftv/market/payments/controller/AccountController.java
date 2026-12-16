package ftv.market.payments.controller;

import ftv.market.common.dto.AccountDto;
import ftv.market.common.dto.CreateAccountRequest;
import ftv.market.common.dto.TopUpRequest;
import ftv.market.payments.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Accounts")
@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @Operation(summary = "Create an account for the user")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccountDto create(@RequestBody CreateAccountRequest request) {
        return accountService.create(request == null ? null : request.userId());
    }

    @Operation(summary = "Top up the account")
    @PostMapping("/{userId}/top-up")
    public AccountDto topUp(@PathVariable String userId, @RequestBody TopUpRequest request) {
        return accountService.topUp(userId, request == null ? null : request.amount());
    }

    @Operation(summary = "Get the account balance")
    @GetMapping("/{userId}")
    public AccountDto get(@PathVariable String userId) {
        return accountService.get(userId);
    }
}
