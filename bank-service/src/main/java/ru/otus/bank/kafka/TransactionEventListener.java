package ru.otus.bank.kafka;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import ru.otus.bank.config.properties.ApplicationProperties;
import ru.otus.bank.config.properties.KafkaProperties;
import ru.otus.bank.service.InboxService;
import ru.otus.bank.utils.JsonUtils;
import ru.otus.common.dto.TransactionConfirmedEvent;
import ru.otus.common.dto.TransactionErrorEvent;

@Slf4j
@Component
@ConditionalOnProperty(prefix = "app.kafka", name = "enabled", havingValue = "true")
public class TransactionEventListener {

    private final InboxService inboxService;
    private final KafkaProperties.KafkaTopicProperties kafkaTopics;
    private final JsonUtils jsonUtils;

    public TransactionEventListener(
            InboxService inboxService,
            ApplicationProperties applicationProperties,
            JsonUtils jsonUtils
    ) {
        this.inboxService = inboxService;
        this.kafkaTopics = applicationProperties.kafka().topics();
        this.jsonUtils = jsonUtils;
    }

    @KafkaListener(topics = "${app.kafka.topics.transaction-confirmed-events}")
    public void onConfirmed(String payload) throws Exception {
        TransactionConfirmedEvent event = jsonUtils.readValueWithException(payload, TransactionConfirmedEvent.class);
        log.debug("Received confirmed event {}", event.eventId());
        if (!inboxService.registerIfNew(event.eventId(), kafkaTopics.transactionConfirmedEvents(), payload)) {
            log.debug("Duplicate confirmed event skipped: {}", event.eventId());
        }
    }

    @KafkaListener(topics = "${app.kafka.topics.transaction-errors-events}")
    public void onError(String payload) throws Exception {
        TransactionErrorEvent event = jsonUtils.readValueWithException(payload, TransactionErrorEvent.class);
        log.debug("Received error event {}", event.eventId());
        if (!inboxService.registerIfNew(event.eventId(), kafkaTopics.transactionErrorsEvents(), payload)) {
            log.debug("Duplicate error event skipped: {}", event.eventId());
        }
    }
}
