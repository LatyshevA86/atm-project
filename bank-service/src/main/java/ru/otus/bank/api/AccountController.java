package ru.otus.bank.api;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.otus.bank.constants.HttpHeaderConstants;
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

@Tag(name = "Счета", description = "Внутренний API управления банковскими счетами")
@RestController
@RequestMapping(ACCOUNTS_BASE)
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @Operation(summary = "Счёт по ID", description = "Возвращает счёт по идентификатору")
    @ApiResponse(responseCode = "403", description = "Отсутствует или неверный X-Internal-Token")
    @GetMapping(BY_ACCOUNT_ID)
    public AccountDto getAccount(@PathVariable Long accountId) {
        return accountService.getAccount(accountId);
    }

    @Operation(summary = "Счёт по ID пользователя", description = "Возвращает счёт пользователя")
    @ApiResponse(responseCode = "403", description = "Отсутствует или неверный X-Internal-Token")
    @GetMapping(BY_USER_ID)
    public AccountDto getAccountByUser(@PathVariable Long userId) {
        return accountService.getAccountByUserId(userId);
    }

    @Operation(summary = "Создать счёт", description = "Создаёт новый счёт для пользователя")
    @ApiResponse(responseCode = "403", description = "Отсутствует или неверный X-Internal-Token")
    @PostMapping(BY_USER_ID)
    public AccountDto createAccount(@PathVariable Long userId) {
        return accountService.createAccount(userId);
    }

    @Operation(summary = "Списание", description = "Списание суммы со счёта")
    @ApiResponse(responseCode = "400", description = "Отсутствует или пустой Idempotency-Key")
    @ApiResponse(responseCode = "403", description = "Отсутствует или неверный X-Internal-Token")
    @ApiResponse(responseCode = "409", description = "Конфликт Idempotency-Key")
    @PostMapping(DEBIT)
    public OperationResponse debit(
            @PathVariable Long accountId,
            @RequestBody OperationRequest request,
            @Parameter(description = "Ключ идемпотентности операции", required = true)
            @RequestHeader(HttpHeaderConstants.IDEMPOTENCY_KEY) String idempotencyKey) {
        return accountService.debit(accountId, request, idempotencyKey);
    }

    @Operation(summary = "Зачисление", description = "Зачисление суммы на счёт")
    @ApiResponse(responseCode = "400", description = "Отсутствует или пустой Idempotency-Key")
    @ApiResponse(responseCode = "403", description = "Отсутствует или неверный X-Internal-Token")
    @ApiResponse(responseCode = "409", description = "Конфликт Idempotency-Key")
    @PostMapping(CREDIT)
    public OperationResponse credit(
            @PathVariable Long accountId,
            @RequestBody OperationRequest request,
            @Parameter(description = "Ключ идемпотентности операции", required = true)
            @RequestHeader(HttpHeaderConstants.IDEMPOTENCY_KEY) String idempotencyKey) {
        return accountService.credit(accountId, request, idempotencyKey);
    }

    @Operation(summary = "История транзакций", description = "Список транзакций по счёту")
    @ApiResponse(responseCode = "403", description = "Отсутствует или неверный X-Internal-Token")
    @GetMapping(TRANSACTIONS)
    public List<TransactionDto> getTransactions(@PathVariable Long accountId) {
        return accountService.getTransactions(accountId);
    }
}
