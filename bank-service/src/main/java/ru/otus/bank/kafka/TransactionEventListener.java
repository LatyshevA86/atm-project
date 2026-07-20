package ru.otus.bank.kafka;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import ru.otus.bank.config.properties.ApplicationProperties;
import ru.otus.bank.config.properties.KafkaProperties;
import ru.otus.bank.service.TransactionEventService;
import ru.otus.bank.utils.JsonUtils;
import ru.otus.common.dto.TransactionConfirmedEvent;
import ru.otus.common.dto.TransactionErrorEvent;

@Slf4j
@Component
@ConditionalOnProperty(prefix = "app.kafka", name = "enabled", havingValue = "true")
public class TransactionEventListener {

    private final TransactionEventService transactionEventService;
    private final KafkaProperties.KafkaTopicProperties kafkaTopics;
    private final JsonUtils jsonUtils;

    public TransactionEventListener(
        TransactionEventService transactionEventService,
        ApplicationProperties applicationProperties,
        JsonUtils jsonUtils
    ) {
        this.transactionEventService = transactionEventService;
        this.kafkaTopics = applicationProperties.kafka().topics();
        this.jsonUtils = jsonUtils;
    }
    // todo rework listeners with only registering InboxConsumer
    @KafkaListener(topics = "${app.kafka.topics.transaction-confirmed-events}")
    public void onConfirmed(String payload) throws Exception {
        TransactionConfirmedEvent event = jsonUtils.readValueWithException(payload, TransactionConfirmedEvent.class);
        log.debug("Received confirmed event {}", event.eventId());
        transactionEventService.handleConfirmed(
            kafkaTopics.transactionConfirmedEvents(),
                event);
    }

    @KafkaListener(topics = "${app.kafka.topics.transaction-errors-events}")
    public void onError(String payload) throws Exception {
        TransactionErrorEvent event = jsonUtils.readValueWithException(payload, TransactionErrorEvent.class);
        log.debug("Received error event {}", event.eventId());
        transactionEventService.handleError(
            kafkaTopics.transactionErrorsEvents(),
                event);
    }
}
