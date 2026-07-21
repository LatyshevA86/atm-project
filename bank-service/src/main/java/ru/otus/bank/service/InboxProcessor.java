package ru.otus.bank.service;

import java.time.OffsetDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.otus.bank.config.properties.ApplicationProperties;
import ru.otus.bank.model.InboxMessage;
import ru.otus.bank.repository.InboxMessageRepository;
import ru.otus.bank.utils.JsonUtils;
import ru.otus.common.dto.TransactionConfirmedEvent;
import ru.otus.common.dto.TransactionErrorEvent;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.inbox.enabled", havingValue = "true", matchIfMissing = true)
public class InboxProcessor {

    private final InboxMessageRepository inboxMessageRepository;
    private final TransactionEventService transactionEventService;
    private final ApplicationProperties applicationProperties;
    private final JsonUtils jsonUtils;

    @Scheduled(fixedDelayString = "${app.inbox.poll-interval-ms:1000}")
    @Transactional
    public void processPending() {
        List<InboxMessage> unprocessed = inboxMessageRepository.findUnprocessed();
        for (InboxMessage message : unprocessed) {
            try {
                processMessage(message);
                message.setNew(false);
                message.setProcessedAt(OffsetDateTime.now());
                inboxMessageRepository.save(message);
            } catch (Exception ex) {
                log.warn("Failed to process inbox event {}: {}", message.getEventId(), ex.getMessage());
                break;
            }
        }
    }

    private void processMessage(InboxMessage message) throws Exception {
        String topic = message.getTopic();
        String confirmedTopic = applicationProperties.kafka().topics().transactionConfirmedEvents();
        String errorTopic = applicationProperties.kafka().topics().transactionErrorsEvents();
        if (topic.equals(confirmedTopic)) {
            TransactionConfirmedEvent event = jsonUtils.readValueWithException(
                    message.getPayload(),
                    TransactionConfirmedEvent.class);
            transactionEventService.handleConfirmed(event);
        } else if (topic.equals(errorTopic)) {
            TransactionErrorEvent event = jsonUtils.readValueWithException(
                    message.getPayload(),
                    TransactionErrorEvent.class);
            transactionEventService.handleError(event);
        } else {
            throw new IllegalStateException("Unknown inbox topic: " + topic);
        }
    }
}
