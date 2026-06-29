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

import static ru.otus.bank.constants.ApiPathConstants.ACCOUNTS_BASE;
import static ru.otus.bank.constants.ApiPathConstants.BY_ACCOUNT_ID;
import static ru.otus.bank.constants.ApiPathConstants.BY_USER_ID;
import static ru.otus.bank.constants.ApiPathConstants.CREDIT;
import static ru.otus.bank.constants.ApiPathConstants.DEBIT;
import static ru.otus.bank.constants.ApiPathConstants.TRANSACTIONS;

@RestController
@RequestMapping(ACCOUNTS_BASE)
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping(BY_ACCOUNT_ID)
    public AccountDto getAccount(@PathVariable Long accountId) {
        return accountService.getAccount(accountId);
    }

    @GetMapping(BY_USER_ID)
    public AccountDto getAccountByUser(@PathVariable Long userId) {
        return accountService.getAccountByUserId(userId);
    }

    @PostMapping(BY_USER_ID)
    public AccountDto createAccount(@PathVariable Long userId) {
        return accountService.createAccount(userId);
    }

    @PostMapping(DEBIT)
    public OperationResponse debit(@PathVariable Long accountId, @RequestBody OperationRequest request) {
        return accountService.debit(accountId, request);
    }

    @PostMapping(CREDIT)
    public OperationResponse credit(@PathVariable Long accountId, @RequestBody OperationRequest request) {
        return accountService.credit(accountId, request);
    }

    @GetMapping(TRANSACTIONS)
    public List<TransactionDto> getTransactions(@PathVariable Long accountId) {
        return accountService.getTransactions(accountId);
    }
}
