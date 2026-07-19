package ru.otus.atmservice.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ru.otus.atm.ATM;
import ru.otus.atm.Denomination;
import ru.otus.atm.exception.ATMException;
import ru.otus.atmservice.AbstractIntegrationTest;
import ru.otus.atmservice.client.RoutingClient;
import ru.otus.atmservice.model.OutboxMessage;
import ru.otus.atmservice.repository.OutboxMessageRepository;
import ru.otus.common.constants.KafkaTopicConstants;
import ru.otus.common.constants.TransactionStatusConstants;
import ru.otus.common.dto.AccountDto;
import ru.otus.common.dto.OperationResponse;

class AtmOutboxIntegrationTest extends AbstractIntegrationTest {

    @MockitoBean
    private RoutingClient routingClient;

    @MockitoBean
    private ATM atm;

    @Autowired
    private OutboxMessageRepository outboxMessageRepository;

    @Test
    void successfulWithdrawEnqueuesConfirmedEvent() {
        when(routingClient.getMyAccount()).thenReturn(AccountDto.builder()
                .id(1L)
                .userId(1L)
                .balance(10000)
                .currency("RUB")
                .build());
        when(routingClient.withdraw(eq(1L), eq(2000L), anyString()))
                .thenReturn(OperationResponse.builder()
                        .success(true)
                        .balance(10000)
                        .message("pending")
                        .transactionId(42L)
                        .status(TransactionStatusConstants.PENDING_CONFIRMATION)
                        .build());
        when(atm.withdraw(2000L)).thenReturn(Map.of(Denomination.ONE_THOUSAND, 2));

        long before = outboxMessageRepository.count();
        atmBusinessService.withdraw(2000, false);

        List<OutboxMessage> messages = unpublishedConfirmed();
        assertThat(outboxMessageRepository.count()).isEqualTo(before + 1);
        assertThat(messages).isNotEmpty();
        assertThat(messages.getLast().getTopic()).isEqualTo(KafkaTopicConstants.ATM_TRANSACTION_CONFIRMED_EVENTS);
        assertThat(messages.getLast().getPayload()).contains("\"transactionId\":42");
    }

    @Test
    void cashFailureAfterPendingEnqueuesErrorEvent() {
        when(routingClient.getMyAccount()).thenReturn(AccountDto.builder()
                .id(1L)
                .userId(1L)
                .balance(10000)
                .currency("RUB")
                .build());
        when(routingClient.withdraw(eq(1L), eq(2000L), anyString()))
                .thenReturn(OperationResponse.builder()
                        .success(true)
                        .balance(10000)
                        .message("pending")
                        .transactionId(77L)
                        .status(TransactionStatusConstants.PENDING_CONFIRMATION)
                        .build());
        when(atm.withdraw(2000L)).thenThrow(new ATMException("no cash"));

        long before = outboxMessageRepository.count();
        try {
            atmBusinessService.withdraw(2000, false);
        } catch (ATMException ignored) {
            // expected
        }

        assertThat(outboxMessageRepository.count()).isEqualTo(before + 1);
        OutboxMessage last = findLastByTopic(KafkaTopicConstants.ATM_TRANSACTION_ERRORS_EVENTS);
        assertThat(last.getPayload()).contains("\"transactionId\":77");
        assertThat(last.getPublishedAt()).isNull();
    }

    @Test
    void successfulDepositEnqueuesConfirmedEvent() {
        Map<Denomination, Integer> banknotes = new EnumMap<>(Denomination.class);
        banknotes.put(Denomination.ONE_THOUSAND, 1);
        when(routingClient.getMyAccount()).thenReturn(AccountDto.builder()
                .id(1L)
                .userId(1L)
                .balance(10000)
                .currency("RUB")
                .build());
        when(routingClient.deposit(eq(1L), eq(1000L), anyString()))
                .thenReturn(OperationResponse.builder()
                        .success(true)
                        .balance(10000)
                        .message("pending")
                        .transactionId(55L)
                        .status(TransactionStatusConstants.PENDING_CONFIRMATION)
                        .build());

        atmBusinessService.deposit(banknotes, false);

        OutboxMessage last = findLastByTopic(KafkaTopicConstants.ATM_TRANSACTION_CONFIRMED_EVENTS);
        assertThat(last.getPayload()).contains("\"transactionId\":55");
        assertThat(last.getPayload()).contains("CREDIT");
    }

    private List<OutboxMessage> unpublishedConfirmed() {
        return outboxMessageRepository.findUnpublished().stream()
                .filter(m -> KafkaTopicConstants.ATM_TRANSACTION_CONFIRMED_EVENTS.equals(m.getTopic()))
                .toList();
    }

    private OutboxMessage findLastByTopic(String topic) {
        return outboxMessageRepository.findUnpublished().stream()
                .filter(m -> topic.equals(m.getTopic()))
                .reduce((a, b) -> b)
                .orElseThrow();
    }
}
