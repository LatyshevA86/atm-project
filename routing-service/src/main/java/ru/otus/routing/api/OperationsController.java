package ru.otus.routing.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import ru.otus.common.dto.AccountDto;
import ru.otus.common.dto.OperationRequest;
import ru.otus.common.dto.OperationResponse;
import ru.otus.routing.client.BankClient;
import ru.otus.routing.constants.HttpHeaderConstants;
import ru.otus.routing.security.SecurityUtils;
import ru.otus.security.AuthenticatedUser;

import static ru.otus.routing.constants.ApiPathConstants.ACCOUNTS_BY_USER;
import static ru.otus.routing.constants.ApiPathConstants.ACCOUNTS_ME;
import static ru.otus.routing.constants.ApiPathConstants.API_BASE;
import static ru.otus.routing.constants.ApiPathConstants.OPERATIONS_DEPOSIT;
import static ru.otus.routing.constants.ApiPathConstants.OPERATIONS_WITHDRAW;

@Tag(name = "Операции со счётом", description = "Получение счёта, снятие и внесение наличных")
@RestController
@RequestMapping(API_BASE)
@RequiredArgsConstructor
public class OperationsController {

    private final BankClient bankClient;

    @Operation(summary = "Мой счёт", description = "Возвращает счёт текущего пользователя (создаёт при отсутствии)")
    @ApiResponse(responseCode = "401", description = "Не авторизован")
    @ApiResponse(responseCode = "403", description = "Администратор не может иметь счёт")
    @GetMapping(ACCOUNTS_ME)
    public AccountDto getMyAccount(@AuthenticationPrincipal AuthenticatedUser user) {
        denyIfAdmin(user);
        return getOrCreateAccount(user.id());
    }

    @Operation(summary = "Снятие наличных", description = "Списание суммы со счёта пользователя")
    @ApiResponse(responseCode = "400", description = "Отсутствует или пустой Idempotency-Key")
    @ApiResponse(responseCode = "401", description = "Не авторизован")
    @ApiResponse(responseCode = "403", description = "Счёт не принадлежит пользователю или пользователь — администратор")
    @ApiResponse(responseCode = "409", description = "Конфликт Idempotency-Key")
    @PostMapping(OPERATIONS_WITHDRAW)
    public OperationResponse withdraw(
            @RequestBody OperationRequest request,
            @Parameter(description = "Ключ идемпотентности операции", required = true)
            @RequestHeader(HttpHeaderConstants.IDEMPOTENCY_KEY) String idempotencyKey,
            @AuthenticationPrincipal AuthenticatedUser user) {
        denyIfAdmin(user);
        AccountDto account = getOrCreateAccount(user.id());
        if (!account.id().equals(request.accountId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Account does not belong to user");
        }
        return bankClient.debit(account.id(), request.amount(), idempotencyKey);
    }

    @Operation(summary = "Внесение наличных", description = "Зачисление суммы на счёт пользователя")
    @ApiResponse(responseCode = "400", description = "Отсутствует или пустой Idempotency-Key")
    @ApiResponse(responseCode = "401", description = "Не авторизован")
    @ApiResponse(responseCode = "403", description = "Счёт не принадлежит пользователю или пользователь — администратор")
    @ApiResponse(responseCode = "409", description = "Конфликт Idempotency-Key")
    @PostMapping(OPERATIONS_DEPOSIT)
    public OperationResponse deposit(
            @RequestBody OperationRequest request,
            @Parameter(description = "Ключ идемпотентности операции", required = true)
            @RequestHeader(HttpHeaderConstants.IDEMPOTENCY_KEY) String idempotencyKey,
            @AuthenticationPrincipal AuthenticatedUser user) {
        denyIfAdmin(user);
        AccountDto account = getOrCreateAccount(user.id());
        if (!account.id().equals(request.accountId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Account does not belong to user");
        }
        return bankClient.credit(account.id(), request.amount(), idempotencyKey);
    }

    @Operation(summary = "Счёт по ID пользователя", description = "Возвращает счёт указанного пользователя (только свой)")
    @ApiResponse(responseCode = "401", description = "Не авторизован")
    @ApiResponse(responseCode = "403", description = "Доступ запрещён")
    @GetMapping(ACCOUNTS_BY_USER)
    public AccountDto getAccountByUser(@PathVariable Long userId, @AuthenticationPrincipal AuthenticatedUser user) {
        denyIfAdmin(user);
        if (!user.id().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied");
        }
        return getOrCreateAccount(userId);
    }

    private void denyIfAdmin(AuthenticatedUser user) {
        if (SecurityUtils.isAdmin(user)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin cannot have bank account");
        }
    }

    private AccountDto getOrCreateAccount(Long userId) {
        try {
            return bankClient.getAccountByUser(userId);
        } catch (Exception ex) {
            return bankClient.createAccount(userId);
        }
    }
}
