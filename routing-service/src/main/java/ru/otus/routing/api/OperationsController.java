package ru.otus.routing.api;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import ru.otus.common.dto.AccountDto;
import ru.otus.common.dto.OperationRequest;
import ru.otus.common.dto.OperationResponse;
import ru.otus.routing.client.BankClient;
import ru.otus.security.AuthenticatedUser;

@RestController
@RequestMapping("/api")
public class OperationsController {

    private final BankClient bankClient;

    public OperationsController(BankClient bankClient) {
        this.bankClient = bankClient;
    }

    @GetMapping("/accounts/me")
    public AccountDto getMyAccount(@AuthenticationPrincipal AuthenticatedUser user) {
        return getOrCreateAccount(user.id());
    }

    @PostMapping("/operations/withdraw")
    public OperationResponse withdraw(
            @RequestBody OperationRequest request, @AuthenticationPrincipal AuthenticatedUser user) {
        AccountDto account = getOrCreateAccount(user.id());
        if (!account.id().equals(request.accountId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Account does not belong to user");
        }
        return bankClient.debit(account.id(), request.amount());
    }

    @PostMapping("/operations/deposit")
    public OperationResponse deposit(
            @RequestBody OperationRequest request, @AuthenticationPrincipal AuthenticatedUser user) {
        AccountDto account = getOrCreateAccount(user.id());
        if (!account.id().equals(request.accountId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Account does not belong to user");
        }
        return bankClient.credit(account.id(), request.amount());
    }

    @GetMapping("/accounts/by-user/{userId}")
    public AccountDto getAccountByUser(@PathVariable Long userId, @AuthenticationPrincipal AuthenticatedUser user) {
        if (!user.id().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied");
        }
        return getOrCreateAccount(userId);
    }

    private AccountDto getOrCreateAccount(Long userId) {
        try {
            return bankClient.getAccountByUser(userId);
        } catch (Exception ex) {
            return bankClient.createAccount(userId);
        }
    }
}
