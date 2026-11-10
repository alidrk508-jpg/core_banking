package com.banking.corebanking.account;

import com.banking.corebanking.transaction.TransactionRequest;
import com.banking.corebanking.transaction.TransactionResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/accounts")
@Tag(name = "Accounts", description = "Account management and banking operations")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a new account")
    public AccountResponse create(@Valid @RequestBody AccountRequest request) {
        return accountService.create(request);
    }

    @GetMapping
    @Operation(summary = "List all accounts")
    public List<AccountResponse> findAll() {
        return accountService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get account details")
    public AccountResponse findById(@PathVariable UUID id) {
        return accountService.findById(id);
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "List accounts for a customer")
    public List<AccountResponse> findByCustomer(@PathVariable UUID customerId) {
        return accountService.findByCustomerId(customerId);
    }

    @GetMapping("/{id}/balance")
    @Operation(summary = "Get account balance")
    public AccountBalanceResponse getBalance(@PathVariable UUID id) {
        return accountService.getBalance(id);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update account status (ACTIVE→BLOCKED/CLOSED, BLOCKED→ACTIVE/CLOSED)")
    public AccountResponse updateStatus(@PathVariable UUID id, @Valid @RequestBody AccountStatusRequest request) {
        return accountService.updateStatus(id, request.status());
    }

    @PostMapping("/{id}/deposit")
    @Operation(summary = "Deposit funds (optional Idempotency-Key)")
    public TransactionResponse deposit(
            @PathVariable UUID id,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @Valid @RequestBody TransactionRequest request) {
        return accountService.deposit(id, request, idempotencyKey);
    }

    @PostMapping("/{id}/withdraw")
    @Operation(summary = "Withdraw funds (optional Idempotency-Key)")
    public TransactionResponse withdraw(
            @PathVariable UUID id,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @Valid @RequestBody TransactionRequest request) {
        return accountService.withdraw(id, request, idempotencyKey);
    }

    @GetMapping("/{id}/transactions")
    @Operation(summary = "Get account transaction history (V1)")
    public List<TransactionResponse> getTransactions(@PathVariable UUID id) {
        return accountService.getTransactions(id);
    }
}
