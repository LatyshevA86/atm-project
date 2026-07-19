package ru.otus.bank;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import ru.otus.bank.enumerator.TransactionStatus;
import ru.otus.bank.model.Account;
import ru.otus.bank.model.Transaction;
import ru.otus.bank.repository.TransactionRepository;
import ru.otus.common.constants.KafkaTopicConstants;
import ru.otus.common.dto.AccountDto;
import ru.otus.common.dto.OperationRequest;
import ru.otus.common.dto.OperationResponse;
import ru.otus.common.dto.TransactionConfirmedEvent;
import ru.otus.common.dto.TransactionErrorEvent;
import org.springframework.beans.factory.annotation.Autowired;

class TransactionEventServiceIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private TransactionRepository transactionRepository;

    @Test
    void confirmedEventIsIdempotent() {
        AccountDto account = accountService.getAccountByUserId(1L);
        long initial = account.balance();
        OperationResponse debit = accountService.debit(
                account.id(),
                OperationRequest.builder().accountId(account.id()).amount(2000).build(),
                "idem-confirm-" + UUID.randomUUID());

        String eventId = UUID.randomUUID().toString();
        TransactionConfirmedEvent event = TransactionConfirmedEvent.builder()
                .eventId(eventId)
                .transactionId(debit.transactionId())
                .accountId(account.id())
                .type("DEBIT")
                .amount(2000)
                .occurredAt("2026-07-19T12:00:00Z")
                .build();

        transactionEventService.handleConfirmed(KafkaTopicConstants.ATM_TRANSACTION_CONFIRMED_EVENTS, event);
        transactionEventService.handleConfirmed(KafkaTopicConstants.ATM_TRANSACTION_CONFIRMED_EVENTS, event);

        assertThat(accountService.getAccount(account.id()).balance()).isEqualTo(initial - 2000);
        assertThat(heldAmount(account.id())).isZero();
        Transaction tx = transactionRepository.findById(debit.transactionId()).orElseThrow();
        assertThat(tx.getStatus()).isEqualTo(TransactionStatus.COMPLETED);
    }

    @Test
    void errorEventReleasesHold() {
        AccountDto account = accountService.getAccountByUserId(1L);
        long initial = account.balance();
        OperationResponse debit = accountService.debit(
                account.id(),
                OperationRequest.builder().accountId(account.id()).amount(1500).build(),
                "idem-error-" + UUID.randomUUID());
        assertThat(heldAmount(account.id())).isEqualTo(1500);

        transactionEventService.handleError(
                KafkaTopicConstants.ATM_TRANSACTION_ERRORS_EVENTS,
                TransactionErrorEvent.builder()
                        .eventId(UUID.randomUUID().toString())
                        .transactionId(debit.transactionId())
                        .accountId(account.id())
                        .type("DEBIT")
                        .amount(1500)
                        .occurredAt("2026-07-19T12:00:00Z")
                        .reason("cash failed")
                        .build());

        assertThat(accountService.getAccount(account.id()).balance()).isEqualTo(initial);
        assertThat(heldAmount(account.id())).isZero();
        Transaction tx = transactionRepository.findById(debit.transactionId()).orElseThrow();
        assertThat(tx.getStatus()).isEqualTo(TransactionStatus.ERROR);
    }

    private long heldAmount(Long accountId) {
        Account entity = accountRepository.findById(accountId).orElseThrow();
        return entity.getHeldAmount();
    }
}
