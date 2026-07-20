package ru.otus.bank.service;

import java.time.OffsetDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.otus.bank.enumerator.TransactionStatus;
import ru.otus.bank.model.Account;
import ru.otus.bank.model.Transaction;
import ru.otus.bank.repository.AccountRepository;
import ru.otus.bank.repository.TransactionRepository;
import ru.otus.common.dto.TransactionConfirmedEvent;
import ru.otus.common.dto.TransactionErrorEvent;

import static ru.otus.bank.enumerator.TransactionStatus.ERROR;
import static ru.otus.bank.enumerator.TransactionStatus.PENDING_CONFIRMATION;
import static ru.otus.bank.enumerator.TransactionType.CREDIT;
import static ru.otus.bank.enumerator.TransactionType.DEBIT;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionEventService {

    private final InboxService inboxService;
    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;

    @Transactional
    public void handleConfirmed(String topic, TransactionConfirmedEvent event) {
        if (!inboxService.tryRegister(event.eventId(), topic)) {
            log.debug("Duplicate confirmed event skipped: {}", event.eventId());
            return;
        }
        // todo block record
        Transaction transaction = transactionRepository.findById(event.transactionId()).orElse(null);
        if (transaction == null) {
            log.warn("Confirmed event for unknown transactionId={}", event.transactionId());
            return;
        }
        if (transaction.getStatus() != PENDING_CONFIRMATION) {
            log.debug("Transaction {} already in status {}", transaction.getId(), transaction.getStatus());
            return;
        }
        // todo block record
        Account account = accountRepository
                .findById(transaction.getAccountId())
                .orElseThrow(() -> new IllegalStateException("Account not found: " + transaction.getAccountId()));
        if (transaction.getType() == DEBIT) {
            account.setBalance(account.getBalance() - transaction.getAmount());
            account.setHeldAmount(account.getHeldAmount() - transaction.getAmount());
        } else if (transaction.getType() == CREDIT) {
            account.setBalance(account.getBalance() + transaction.getAmount());
        }
        accountRepository.save(account);
        transaction.setStatus(TransactionStatus.COMPLETED);
        transaction.setUpdatedAt(OffsetDateTime.now());
        transactionRepository.save(transaction);
    }

    @Transactional
    public void handleError(String topic, TransactionErrorEvent event) {
        if (!inboxService.tryRegister(event.eventId(), topic)) {
            log.debug("Duplicate error event skipped: {}", event.eventId());
            return;
        }
        // todo block record
        Transaction transaction = transactionRepository.findById(event.transactionId()).orElse(null);
        if (transaction == null) {
            log.warn("Error event for unknown transactionId={}", event.transactionId());
            return;
        }
        if (transaction.getStatus() != PENDING_CONFIRMATION) {
            log.debug("Transaction {} already in status {}", transaction.getId(), transaction.getStatus());
            return;
        }
        if (transaction.getType() == DEBIT) {
            // todo block record
            Account account = accountRepository
                    .findById(transaction.getAccountId())
                    .orElseThrow(() -> new IllegalStateException("Account not found: " + transaction.getAccountId()));
            account.setHeldAmount(account.getHeldAmount() - transaction.getAmount());
            accountRepository.save(account);
        }
        transaction.setStatus(ERROR);
        transaction.setUpdatedAt(OffsetDateTime.now());
        transactionRepository.save(transaction);
        log.info("Transaction {} marked ERROR: {}", transaction.getId(), event.reason());
    }
}
