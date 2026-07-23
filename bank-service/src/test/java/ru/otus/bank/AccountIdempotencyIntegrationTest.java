package ru.otus.bank;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import ru.otus.bank.model.Account;
import ru.otus.common.dto.AccountDto;
import ru.otus.common.dto.OperationRequest;
import ru.otus.common.dto.OperationResponse;

class AccountIdempotencyIntegrationTest extends AbstractIntegrationTest {

    @Test
    void debitWithSameKeyIsReplayedWithoutDoubleHold() {
        AccountDto account = accountService.getAccountByUserId(1L);
        long initial = account.balance();
        long initialHeld = heldAmount(account.id());
        String key = "idem-debit-replay-" + UUID.randomUUID();
        var request = OperationRequest.builder()
                .accountId(account.id())
                .amount(1000)
                .build();

        OperationResponse first = accountService.debit(account.id(), request, key);
        OperationResponse second = accountService.debit(account.id(), request, key);

        assertThat(second).isEqualTo(first);
        assertThat(accountService.getAccount(account.id()).balance()).isEqualTo(initial);
        assertThat(heldAmount(account.id())).isEqualTo(initialHeld + 1000);
    }

    @Test
    void debitWithSameKeyButDifferentAmountIsConflict() {
        AccountDto account = accountService.getAccountByUserId(1L);
        Long accountId = account.id();
        String key = "idem-debit-conflict-" + UUID.randomUUID();
        var firstRequest = OperationRequest.builder()
                .accountId(accountId)
                .amount(1000)
                .build();
        var secondRequest = OperationRequest.builder()
                .accountId(accountId)
                .amount(2000)
                .build();

        accountService.debit(accountId, firstRequest, key);

        assertThatThrownBy(() -> accountService.debit(accountId, secondRequest, key))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                .isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void debitWithBlankKeyIsRejected() {
        AccountDto account = accountService.getAccountByUserId(1L);
        Long accountId = account.id();
        var request = OperationRequest.builder()
                .accountId(accountId)
                .amount(1000)
                .build();

        assertThatThrownBy(() -> accountService.debit(accountId, request, "  "))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void debitWithNullKeyIsRejected() {
        AccountDto account = accountService.getAccountByUserId(1L);
        Long accountId = account.id();
        var request = OperationRequest.builder()
                .accountId(accountId)
                .amount(1000)
                .build();

        assertThatThrownBy(() -> accountService.debit(accountId, request, null))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void debitInsufficientFundsIsCachedAndReplayed() {
        AccountDto account = accountService.getAccountByUserId(1L);
        long balance = account.balance();
        String key = "idem-debit-insufficient-" + UUID.randomUUID();
        var request = OperationRequest.builder()
                .accountId(account.id())
                .amount(balance + 1)
                .build();

        OperationResponse first = accountService.debit(account.id(), request, key);
        OperationResponse second = accountService.debit(account.id(), request, key);

        assertThat(first.success()).isFalse();
        assertThat(second).isEqualTo(first);
        assertThat(accountService.getAccount(account.id()).balance()).isEqualTo(balance);
    }

    private long heldAmount(Long accountId) {
        Account entity = accountRepository.findById(accountId).orElseThrow();
        return entity.getHeldAmount();
    }
}
