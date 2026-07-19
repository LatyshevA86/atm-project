package ru.otus.atmservice.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ru.otus.atm.exception.ATMException;
import ru.otus.atmservice.config.properties.ApplicationProperties;
import ru.otus.atmservice.model.OutboxMessage;
import ru.otus.atmservice.repository.OutboxMessageRepository;
import ru.otus.common.dto.TransactionConfirmedEvent;
import ru.otus.common.dto.TransactionErrorEvent;

@Service
@RequiredArgsConstructor
public class OutboxService {

    private final OutboxMessageRepository outboxMessageRepository;
    private final ApplicationProperties applicationProperties;
    private final ObjectMapper objectMapper;

    @Transactional(propagation = Propagation.MANDATORY)
    public void enqueueConfirmed(Long transactionId, Long accountId, String type, long amount) {
        TransactionConfirmedEvent event = TransactionConfirmedEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .transactionId(transactionId)
                .accountId(accountId)
                .type(type)
                .amount(amount)
                .occurredAt(OffsetDateTime.now().toString())
                .build();
        save(applicationProperties.kafka().topics().transactionConfirmedEvents(), event.eventId(), toJson(event));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void enqueueError(Long transactionId, Long accountId, String type, long amount, String reason) {
        TransactionErrorEvent event = TransactionErrorEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .transactionId(transactionId)
                .accountId(accountId)
                .type(type)
                .amount(amount)
                .occurredAt(OffsetDateTime.now().toString())
                .reason(reason)
                .build();
        save(applicationProperties.kafka().topics().transactionErrorsEvents(), event.eventId(), toJson(event));
    }

    private void save(String topic, String eventId, String payload) {
        OutboxMessage message = OutboxMessage.builder()
                .eventId(eventId)
                .topic(topic)
                .payload(payload)
                .createdAt(OffsetDateTime.now())
                .build();
        outboxMessageRepository.save(message);
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException ex) {
            throw new ATMException("Ошибка сериализации outbox события");
        }
    }
}
