package ru.otus.atmservice.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.OffsetDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.otus.atmservice.model.OutboxMessage;
import ru.otus.atmservice.repository.OutboxMessageRepository;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnBean(KafkaTemplate.class)
@ConditionalOnProperty(name = "app.outbox.enabled", havingValue = "true", matchIfMissing = true)
public class OutboxPublisher {

    private final OutboxMessageRepository outboxMessageRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Scheduled(fixedDelayString = "${app.outbox.poll-interval-ms:1000}")
    @Transactional
    public void publishPending() {
        List<OutboxMessage> unpublished = outboxMessageRepository.findUnpublished();
        for (OutboxMessage message : unpublished) {
            try {
                String key = extractTransactionIdKey(message.getPayload());
                kafkaTemplate.send(message.getTopic(), key, message.getPayload()).get();
                message.setPublishedAt(OffsetDateTime.now());
                outboxMessageRepository.save(message);
            } catch (Exception ex) {
                log.warn("Failed to publish outbox event {}: {}", message.getEventId(), ex.getMessage());
                break;
            }
        }
    }

    private String extractTransactionIdKey(String payload) throws Exception {
        JsonNode node = objectMapper.readTree(payload);
        JsonNode transactionId = node.get("transactionId");
        return transactionId == null || transactionId.isNull() ? null : transactionId.asText();
    }
}
