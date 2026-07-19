package ru.otus.bank;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import ru.otus.bank.model.Account;
import ru.otus.common.constants.KafkaTopicConstants;
import ru.otus.common.constants.TransactionStatusConstants;
import ru.otus.common.dto.AccountDto;
import ru.otus.common.dto.OperationRequest;
import ru.otus.common.dto.OperationResponse;
import ru.otus.common.dto.TransactionConfirmedEvent;

class AccountServiceIntegrationTest extends AbstractIntegrationTest {

    @Test
    void shouldCreatePendingDebitAndCreditThenApplyOnConfirm() {
        AccountDto account = accountService.getAccountByUserId(1L);
        long initialBalance = account.balance();

        OperationResponse debitResponse = accountService.debit(
                account.id(),
                OperationRequest.builder()
                        .accountId(account.id())
                        .amount(5000)
                        .build(),
                "idem-debit-" + UUID.randomUUID());
        assertThat(debitResponse.success()).isTrue();
        assertThat(debitResponse.balance()).isEqualTo(initialBalance);
        assertThat(debitResponse.status()).isEqualTo(TransactionStatusConstants.PENDING_CONFIRMATION);
        assertThat(debitResponse.transactionId()).isNotNull();
        assertThat(heldAmount(account.id())).isEqualTo(5000);

        transactionEventService.handleConfirmed(
                KafkaTopicConstants.ATM_TRANSACTION_CONFIRMED_EVENTS,
                TransactionConfirmedEvent.builder()
                        .eventId(UUID.randomUUID().toString())
                        .transactionId(debitResponse.transactionId())
                        .accountId(account.id())
                        .type("DEBIT")
                        .amount(5000)
                        .occurredAt("2026-07-19T12:00:00Z")
                        .build());

        assertThat(accountService.getAccount(account.id()).balance()).isEqualTo(initialBalance - 5000);
        assertThat(heldAmount(account.id())).isZero();

        OperationResponse creditResponse = accountService.credit(
                account.id(),
                OperationRequest.builder()
                        .accountId(account.id())
                        .amount(3000)
                        .build(),
                "idem-credit-" + UUID.randomUUID());
        assertThat(creditResponse.success()).isTrue();
        assertThat(creditResponse.balance()).isEqualTo(initialBalance - 5000);
        assertThat(creditResponse.status()).isEqualTo(TransactionStatusConstants.PENDING_CONFIRMATION);

        transactionEventService.handleConfirmed(
                KafkaTopicConstants.ATM_TRANSACTION_CONFIRMED_EVENTS,
                TransactionConfirmedEvent.builder()
                        .eventId(UUID.randomUUID().toString())
                        .transactionId(creditResponse.transactionId())
                        .accountId(account.id())
                        .type("CREDIT")
                        .amount(3000)
                        .occurredAt("2026-07-19T12:00:00Z")
                        .build());

        assertThat(accountService.getAccount(account.id()).balance()).isEqualTo(initialBalance - 2000);
    }

    @Test
    void shouldRejectDebitWhenInsufficientFunds() {
        AccountDto account = accountService.getAccountByUserId(1L);

        OperationResponse response = accountService.debit(
                account.id(),
                OperationRequest.builder()
                        .accountId(account.id())
                        .amount(account.balance() + 1)
                        .build(),
                "idem-insufficient-" + UUID.randomUUID());

        assertThat(response.success()).isFalse();
        assertThat(response.message()).contains("Insufficient");
    }

    private long heldAmount(Long accountId) {
        Account entity = accountRepository.findById(accountId).orElseThrow();
        return entity.getHeldAmount();
    }
}
