package ru.otus.bank.api;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.otus.bank.service.AccountService;
import ru.otus.common.dto.AccountDto;
import ru.otus.common.dto.OperationRequest;
import ru.otus.common.dto.OperationResponse;
import ru.otus.common.dto.TransactionDto;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/{id}")
    public AccountDto getAccount(@PathVariable Long id) {
        return accountService.getAccount(id);
    }

    @GetMapping("/by-user/{userId}")
    public AccountDto getAccountByUser(@PathVariable Long userId) {
        return accountService.getAccountByUserId(userId);
    }

    @PostMapping("/by-user/{userId}")
    public AccountDto createAccount(@PathVariable Long userId) {
        return accountService.createAccount(userId);
    }

    @PostMapping("/{id}/debit")
    public OperationResponse debit(@PathVariable Long id, @RequestBody OperationRequest request) {
        return accountService.debit(id, request);
    }

    @PostMapping("/{id}/credit")
    public OperationResponse credit(@PathVariable Long id, @RequestBody OperationRequest request) {
        return accountService.credit(id, request);
    }

    @GetMapping("/{id}/transactions")
    public List<TransactionDto> getTransactions(@PathVariable Long id) {
        return accountService.getTransactions(id);
    }
}
