package ru.otus.bank.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import ru.otus.bank.config.properties.ApplicationProperties;
import ru.otus.bank.service.TransactionEventService;
import ru.otus.common.dto.TransactionConfirmedEvent;
import ru.otus.common.dto.TransactionErrorEvent;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app.kafka", name = "enabled", havingValue = "true")
public class TransactionEventListener {

    private final TransactionEventService transactionEventService;
    private final ApplicationProperties applicationProperties;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "${app.kafka.topics.transaction-confirmed-events}")
    public void onConfirmed(String payload) throws Exception {
        TransactionConfirmedEvent event = objectMapper.readValue(payload, TransactionConfirmedEvent.class);
        log.debug("Received confirmed event {}", event.eventId());
        transactionEventService.handleConfirmed(
                applicationProperties.kafka().topics().transactionConfirmedEvents(),
                event);
    }

    @KafkaListener(topics = "${app.kafka.topics.transaction-errors-events}")
    public void onError(String payload) throws Exception {
        TransactionErrorEvent event = objectMapper.readValue(payload, TransactionErrorEvent.class);
        log.debug("Received error event {}", event.eventId());
        transactionEventService.handleError(
                applicationProperties.kafka().topics().transactionErrorsEvents(),
                event);
    }
}
