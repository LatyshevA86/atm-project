package ru.otus.bank;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import ru.otus.bank.enumerator.TransactionStatus;
import ru.otus.bank.model.Account;
import ru.otus.bank.model.InboxMessage;
import ru.otus.bank.repository.InboxMessageRepository;
import ru.otus.bank.repository.TransactionRepository;
import ru.otus.bank.service.InboxProcessor;
import ru.otus.bank.service.InboxService;
import ru.otus.common.constants.KafkaTopicConstants;
import ru.otus.common.dto.AccountDto;
import ru.otus.common.dto.OperationRequest;
import ru.otus.common.dto.OperationResponse;
import ru.otus.common.dto.TransactionConfirmedEvent;

class InboxIntegrationTest extends AbstractIntegrationTest {

    private static final long UNKNOWN_TRANSACTION_ID = 999_999L;

    @Autowired
    private InboxService inboxService;

    @Autowired
    private InboxProcessor inboxProcessor;

    @Autowired
    private InboxMessageRepository inboxMessageRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void cleanInbox() {
        inboxMessageRepository.deleteAll();
    }

    @Test
    void registerIfNewIsIdempotent() {
        String eventId = UUID.randomUUID().toString();
        String payload = confirmedPayload(eventId, UNKNOWN_TRANSACTION_ID);

        assertThat(inboxService.registerIfNew(
                eventId,
                KafkaTopicConstants.ATM_TRANSACTION_CONFIRMED_EVENTS,
                payload)).isTrue();
        assertThat(inboxService.registerIfNew(
                eventId,
                KafkaTopicConstants.ATM_TRANSACTION_CONFIRMED_EVENTS,
                payload)).isFalse();
        assertThat(inboxMessageRepository.findById(eventId)).isPresent();

        InboxMessage message = inboxMessageRepository.findById(eventId).orElseThrow();
        assertThat(message.getProcessedAt()).isNull();
    }

    @Test
    void processorAppliesConfirmedEventAndMarksProcessed() throws Exception {
        AccountDto account = accountService.getAccountByUserId(1L);
        OperationResponse debit = accountService.debit(
                account.id(),
                OperationRequest.builder().accountId(account.id()).amount(2000).build(),
                "idem-inbox-" + UUID.randomUUID());

        String eventId = UUID.randomUUID().toString();
        TransactionConfirmedEvent event = TransactionConfirmedEvent.builder()
                .eventId(eventId)
                .transactionId(debit.transactionId())
                .accountId(account.id())
                .type("DEBIT")
                .amount(2000)
                .occurredAt("2026-07-19T12:00:00Z")
                .build();
        String payload = objectMapper.writeValueAsString(event);

        inboxService.registerIfNew(
                eventId,
                KafkaTopicConstants.ATM_TRANSACTION_CONFIRMED_EVENTS,
                payload);

        long balanceBeforeConfirm = accountService.getAccount(account.id()).balance();

        inboxProcessor.processPending();

        assertThat(accountService.getAccount(account.id()).balance()).isEqualTo(balanceBeforeConfirm - 2000);
        assertThat(heldAmount(account.id())).isZero();
        assertThat(transactionRepository.findById(debit.transactionId()).orElseThrow().getStatus())
                .isEqualTo(TransactionStatus.COMPLETED);

        InboxMessage message = inboxMessageRepository.findById(eventId).orElseThrow();
        assertThat(message.getProcessedAt()).isNotNull();

        inboxProcessor.processPending();
        assertThat(accountService.getAccount(account.id()).balance()).isEqualTo(balanceBeforeConfirm - 2000);
    }

    private long heldAmount(Long accountId) {
        Account entity = accountRepository.findById(accountId).orElseThrow();
        return entity.getHeldAmount();
    }

    private String confirmedPayload(String eventId, long transactionId) {
        return """
                {
                  "eventId": "%s",
                  "transactionId": %d,
                  "accountId": 1,
                  "type": "DEBIT",
                  "amount": 2000,
                  "occurredAt": "2026-07-19T12:00:00Z"
                }
                """.formatted(eventId, transactionId);
    }
}
